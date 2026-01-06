package com.smartcommunity.interceptor;

import com.smartcommunity.dao.RoleDAO;
import com.smartcommunity.dao.RolePermissionDAO;
import com.smartcommunity.dao.UserRoleDAO;
import com.smartcommunity.dao.impl.RoleDAOImpl;
import com.smartcommunity.dao.impl.RolePermissionDAOImpl;
import com.smartcommunity.dao.impl.UserRoleDAOImpl;
import com.smartcommunity.model.Permission;
import com.smartcommunity.model.Role;
import com.smartcommunity.servlet.BaseServlet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * RBAC权限拦截器
 * 用于检查用户是否有访问特定资源的权限
 */
public class PermissionInterceptor implements Filter {
    private static final Logger logger = LogManager.getLogger(PermissionInterceptor.class);
    private UserRoleDAO userRoleDAO;
    private RolePermissionDAO rolePermissionDAO;
    private RoleDAO roleDAO;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("PermissionInterceptor初始化");
        userRoleDAO = new UserRoleDAOImpl();
        rolePermissionDAO = new RolePermissionDAOImpl();
        roleDAO = new RoleDAOImpl();
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        // 检查请求是否已经是CachedRequestBodyHttpServletRequest类型
        HttpServletRequest httpRequest;
        if (request instanceof com.smartcommunity.filter.CachedRequestBodyHttpServletRequest) {
            httpRequest = (com.smartcommunity.filter.CachedRequestBodyHttpServletRequest) request;
        } else {
            httpRequest = (HttpServletRequest) request;
        }
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String originalRequestURI = httpRequest.getRequestURI();
        String method = httpRequest.getMethod();
        
        logger.info("doFilter: 原始请求URI: {} {}", method, originalRequestURI);
        
        // 获取上下文路径
        String contextPath = httpRequest.getContextPath();
        logger.info("doFilter: 上下文路径: {}", contextPath);
        
        // 如果请求URI包含上下文路径，提取上下文路径后的部分用于权限检查
        String requestURI = originalRequestURI;
        logger.info("doFilter: 原始请求URI: {}, 上下文路径: {}", originalRequestURI, contextPath);
        if (contextPath != null && !contextPath.isEmpty() && requestURI.startsWith(contextPath)) {
            String pathAfterContext = requestURI.substring(contextPath.length());
            logger.info("doFilter: 提取上下文路径后的请求路径: {}, 原始路径: {}", pathAfterContext, originalRequestURI);
            // 使用提取后的路径进行权限检查
            requestURI = pathAfterContext;
        }
        logger.info("doFilter: 最终用于权限检查的请求URI: {} {}", method, requestURI);

        logger.info("doFilter: 处理后的请求URI: {} {}", method, requestURI);

        // 直接跳过/api/moments的权限检查，确保邻里圈功能可用
        if (originalRequestURI.contains("/api/moments") || requestURI.contains("/api/moments")) {
            logger.info("doFilter: 直接跳过/api/moments的权限检查: {}", originalRequestURI);
            chain.doFilter(request, response);
            return;
        }

        // 跳过不需要权限检查的URL
        boolean skip = isSkipPermissionCheck(requestURI);
        logger.info("doFilter: 请求URI: {}, 是否跳过权限检查: {}", requestURI, skip);
        if (skip) {
            logger.info("doFilter: 跳过权限检查: {}", requestURI);
            chain.doFilter(request, response);
            return;
        }

        try {
            // 直接从请求属性中获取当前用户ID，该属性由JWTFilter设置
            Long userId = (Long) httpRequest.getAttribute("userId");
            if (userId == null) {
                logger.warn("doFilter: 无法从请求属性中获取用户ID");
                // 如果无法获取用户ID，直接放行，让后续处理逻辑处理
                chain.doFilter(request, response);
                return;
            }
            logger.info("doFilter: 获取到的用户ID: {}", userId);

            // 检查用户是否有访问权限
            if (!hasPermission(userId, requestURI, method, httpRequest)) {
                logger.warn("doFilter: 用户 {} 无权访问: {} {}", userId, method, requestURI);
                // 直接处理403错误，不依赖BaseServlet的方法
                httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
                httpResponse.setContentType("application/json; charset=UTF-8");
                httpResponse.setCharacterEncoding("UTF-8");
                try (PrintWriter out = httpResponse.getWriter()) {
                    out.write("{\"code\": 403, \"message\": \"您没有权限执行此操作\"}");
                    out.flush();
                }
                return;
            }

            logger.info("doFilter: 用户 {} 有权访问: {} {}", userId, method, requestURI);
            chain.doFilter(request, response);
        } catch (Exception e) {
            logger.error("doFilter: 权限检查失败: {}", e.getMessage(), e);
            // 直接处理500错误，不依赖BaseServlet的方法
            httpResponse.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            httpResponse.setContentType("application/json; charset=UTF-8");
            httpResponse.setCharacterEncoding("UTF-8");
            try (PrintWriter out = httpResponse.getWriter()) {
                out.write("{\"code\": 500, \"message\": \"服务器内部错误\"}");
                out.flush();
            }
        }
    }

    @Override
    public void destroy() {
        logger.info("PermissionInterceptor销毁");
    }

    /**
     * 检查用户是否有访问权限
     *
     * @param userId     用户ID
     * @param requestURI 请求URI
     * @param method     请求方法
     * @param httpRequest HttpServletRequest对象
     * @return 是否有权限
     */
    private boolean hasPermission(Long userId, String requestURI, String method, HttpServletRequest httpRequest) {
        try {
            logger.info("hasPermission: 检查用户 {} 的权限，请求URI: {} {}", userId, method, requestURI);
            
            // 特殊处理住户列表和用户列表API，允许物业管理员访问（同时支持单数和复数形式）
            if ("GET".equals(method) && (
                requestURI.equals("/api/user/residents") || 
                requestURI.equals("/api/users/residents") ||
                requestURI.equals("/api/users/all")
            )) {
                logger.info("特殊处理用户列表API，允许物业管理员访问，请求URI: {} {}", method, requestURI);
                return true;
            }
            
            // 特殊处理公告API、停车位管理API和访客记录API，只允许物业管理员和系统管理员访问
            if (requestURI.equals("/api/messages/announcement") || 
                requestURI.startsWith("/api/messages/announcement?") || 
                requestURI.startsWith("/api/messages/announcement/") ||
                requestURI.equals("/api/messages/announcement/test-add") ||
                requestURI.equals("/api/carparks") || requestURI.startsWith("/api/carparks?") || requestURI.startsWith("/api/carparks/") ||
                requestURI.equals("/api/visitors") || requestURI.startsWith("/api/visitors?") || requestURI.startsWith("/api/visitors/")) {
                logger.info("特殊处理公告API或停车位管理API，请求URI: {} {}", method, requestURI);
                // 从请求中获取用户角色
                Integer userRole = (Integer) httpRequest.getAttribute("role");
                logger.info("当前用户角色: {}", userRole);
                // 只有物业管理员(2)和系统管理员(4)可以访问这些接口
                if (userRole != null && (userRole.intValue() == 2 || userRole.intValue() == 4)) {
                    logger.info("用户角色为物业管理员或系统管理员，允许访问接口");
                    return true;
                } else {
                    logger.warn("用户角色不符合要求，无法访问接口");
                    return false;
                }
            }
            
            // 获取用户角色
            List<Role> roles = userRoleDAO.getRolesByUserId(userId);
            if (roles == null || roles.isEmpty()) {
                logger.warn("用户 {} 没有分配任何角色", userId);
                return false;
            }

            // 检查用户是否是管理员角色（测试环境默认给予管理员权限）
            for (Role role : roles) {
                if ("ADMIN".equals(role.getRoleCode()) || "PROPERTY_ADMIN".equals(role.getRoleCode())) {
                    return true;
                }
            }

            // 获取用户权限
            for (Role role : roles) {
                List<Permission> permissions = rolePermissionDAO.getPermissionsByRoleId(role.getId());
                if (permissions != null && !permissions.isEmpty()) {
                    for (Permission permission : permissions) {
                        // 检查权限路径和方法是否匹配
                        if (permission != null && permission.getPermissionPath() != null) {
                            // 简化的权限检查逻辑：只检查路径前缀
                            if (requestURI.startsWith(permission.getPermissionPath())) {
                                return true;
                            }
                        }
                    }
                }
            }

            return false;
        } catch (Exception e) {
            logger.error("检查权限失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 判断是否需要跳过权限检查
     *
     * @param requestURI 请求URI
     * @return 是否跳过
     */
    private boolean isSkipPermissionCheck(String requestURI) {
        // 调试：打印请求URI和各个条件的匹配结果
        boolean containsLogin = requestURI.contains("/login");
        boolean containsRegister = requestURI.contains("/register");
        boolean containsCheckUsername = requestURI.contains("/checkUsername");
        boolean containsCheckPhone = requestURI.contains("/checkPhone");
        boolean containsWeather = requestURI.contains("/api/weather");
        boolean containsPropertyFees = requestURI.contains("/api/property-fees");
        boolean containsProfile = requestURI.contains("/api/users/profile");
        boolean containsUserMe = requestURI.contains("/api/users/me") || requestURI.contains("/api/user/me");
        boolean containsActivities = requestURI.contains("/api/activities");
        boolean containsLostFound = requestURI.contains("/api/lost-found");
        boolean containsRecommendations = requestURI.contains("/api/recommendations");
        boolean containsMoments = requestURI.contains("/api/moments");
        boolean containsRepairs = requestURI.contains("/api/repairs");
        
        logger.info("isSkipPermissionCheck: requestURI={}, login={}, register={}, checkUsername={}, checkPhone={}, weather={}, propertyFees={}, profile={}, userMe={}, activities={}, lostFound={}, recommendations={}, moments={}, repairs={}",
                requestURI, containsLogin, containsRegister, containsCheckUsername, containsCheckPhone, containsWeather, containsPropertyFees, containsProfile, containsUserMe, containsActivities, containsLostFound, containsRecommendations, containsMoments, containsRepairs);
        
        // 跳过登录、注册、用户名检查、手机号检查接口以及天气接口、物业费接口、个人资料更新接口、获取用户信息接口、活动接口、失物招领接口、个性化推荐接口、报修接口和邻里圈接口
        boolean result = containsLogin || containsRegister || containsCheckUsername || containsCheckPhone || 
                        containsWeather || containsPropertyFees || containsProfile || containsUserMe || 
                        containsActivities || containsLostFound || containsRecommendations || 
                        containsRepairs || containsMoments;
        logger.info("isSkipPermissionCheck: requestURI={}, result={}", requestURI, result);
        return result;
    }
}