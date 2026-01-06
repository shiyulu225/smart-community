package com.smartcommunity.filter;

import com.smartcommunity.utils.JWTUtil;
import io.jsonwebtoken.Claims;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/**
 * JWT认证过滤器，用于保护API接口
 */
public class JWTFilter implements Filter {
    private static final Logger logger = LogManager.getLogger(JWTFilter.class);
    
    // 不需要认证的路径
    private static final Set<String> EXCLUDE_PATHS = new HashSet<>();
    
    static {
        // 用户认证相关路径不需要JWT认证
        // 同时支持单数和复数路径
        EXCLUDE_PATHS.add("/api/user/register");
        EXCLUDE_PATHS.add("/api/user/login");
        EXCLUDE_PATHS.add("/api/user/checkUsername");
        EXCLUDE_PATHS.add("/api/user/checkPhone");
        EXCLUDE_PATHS.add("/api/user/refreshToken");
        EXCLUDE_PATHS.add("/api/users/register");
        EXCLUDE_PATHS.add("/api/users/login");
        EXCLUDE_PATHS.add("/api/users/checkUsername");
        EXCLUDE_PATHS.add("/api/users/checkPhone");
        EXCLUDE_PATHS.add("/api/users/refreshToken");
        EXCLUDE_PATHS.add("/api/health");
        // 物业费相关路径不需要JWT认证（测试环境）
        EXCLUDE_PATHS.add("/api/property-fees");
        EXCLUDE_PATHS.add("/api/property-fees/pay");
        EXCLUDE_PATHS.add("/api/property-fees/records");
        // 停车位相关路径需要JWT认证
        // EXCLUDE_PATHS.add("/api/carparks");
        // EXCLUDE_PATHS.add("/api/carparks/available");
        // 访客相关路径需要JWT认证
        // EXCLUDE_PATHS.add("/api/visitors");
        // EXCLUDE_PATHS.add("/api/visitors/resident");
        // 推荐内容相关路径不需要JWT认证
        EXCLUDE_PATHS.add("/api/recommendations");
        EXCLUDE_PATHS.add("/api/recommendations/");
        // 活动相关路径的认证控制
        // 注意：活动列表和活动详情不需要认证，但活动发布需要认证
        // 因此不将"/api/activities"添加到排除列表，而是在doFilter方法中根据请求方法单独处理
        EXCLUDE_PATHS.add("/api/activities/register");
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("JWTFilter初始化完成");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 使用CachedRequestBodyHttpServletRequest包装请求，允许多次读取请求体
        CachedRequestBodyHttpServletRequest cachedRequest;
        if (httpRequest instanceof CachedRequestBodyHttpServletRequest) {
            cachedRequest = (CachedRequestBodyHttpServletRequest) httpRequest;
        } else {
            cachedRequest = new CachedRequestBodyHttpServletRequest(httpRequest);
        }
        
        String requestURI = cachedRequest.getRequestURI();
        String requestMethod = cachedRequest.getMethod();
        
        // 直接检查登录、注册和刷新令牌路径，确保它们总是被跳过认证
        if (requestURI.contains("/api/user/login") || 
            requestURI.contains("/api/users/login") ||
            requestURI.contains("/api/user/register") || 
            requestURI.contains("/api/users/register") ||
            requestURI.contains("/api/user/refreshToken") || 
            requestURI.contains("/api/users/refreshToken") ||
            requestURI.contains("/api/auth/login")) {
            logger.info("直接跳过认证，请求路径: {}", requestURI);
            chain.doFilter(cachedRequest, response);
            return;
        }
        
        // 特殊处理活动路径：GET请求的活动列表和详情不需要认证，POST请求的活动发布需要认证
        if (requestURI.contains("/api/activities")) {
            String relativePath = requestURI;
            if (requestURI.contains("/api/")) {
                int apiIndex = requestURI.indexOf("/api/");
                relativePath = requestURI.substring(apiIndex);
            }
            
            // GET请求的活动列表、活动详情和二维码不需要认证
            if (requestMethod.equals("GET")) {
                // 检查是否是活动列表、活动详情或二维码路径
                boolean isActivitiesList = relativePath.equals("/api/activities");
                boolean isActivityDetail = relativePath.startsWith("/api/activities/") && relativePath.split("/").length == 4;
                boolean isQRCode = relativePath.contains("/qrcode");
                
                if (isActivitiesList || isActivityDetail || isQRCode) {
                    logger.debug("GET请求的活动列表/详情/二维码，跳过认证: {}", requestURI);
                    chain.doFilter(cachedRequest, response);
                    return;
                }
            }
        }
        
        // 检查路径是否需要排除认证
        if (isExcludedPath(requestURI)) {
            logger.debug("跳过认证检查，请求路径: {}", requestURI);
            chain.doFilter(cachedRequest, response);
            return;
        }
        
        // 从请求头中获取Authorization令牌
        String authorizationHeader = cachedRequest.getHeader("Authorization");
        
        // 检查令牌是否存在
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            logger.error("缺少有效的JWT令牌，请求路径: {}", requestURI);
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            httpResponse.setContentType("application/json; charset=UTF-8");
            httpResponse.getWriter().write("{\"code\":401,\"message\":\"未授权访问\",\"data\":null}");
            return;
        }
        
        // 提取令牌（去除Bearer前缀）
        String token = authorizationHeader.substring(7);
        
        // 验证令牌是否有效
        if (!JWTUtil.validateToken(token)) {
            logger.error("无效的JWT令牌，请求路径: {}", requestURI);
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            httpResponse.setContentType("application/json; charset=UTF-8");
            httpResponse.getWriter().write("{\"code\":401,\"message\":\"无效的令牌\",\"data\":null}");
            return;
        }
        
        // 从令牌中提取用户信息
        Claims claims = JWTUtil.getClaimsFromToken(token);
        Long userId = JWTUtil.getUserIdFromToken(token);
        String username = JWTUtil.getUsernameFromToken(token);
        Integer role = JWTUtil.getRoleFromToken(token);
        Integer authStatus = claims != null ? claims.get("authStatus", Integer.class) : null;
        
        // 打印所有claims信息用于调试
        logger.info("JWT令牌中的所有claims: {}", claims);
        logger.info("从JWT令牌中提取的用户信息 - userId: {}, username: {}, role: {}, authStatus: {}", userId, username, role, authStatus);
        
        // 打印角色的详细信息，包括类型和值
        if (role != null) {
            logger.info("角色对象详细信息: 类型={}, 值={}, intValue()={}", role.getClass().getName(), role, role.intValue());
        } else {
            logger.error("无法从JWT令牌中提取角色信息，角色为null");
        }
        
        // 验证用户信息是否存在
        if (userId == null || username == null || role == null) {
            logger.error("JWT令牌中缺少必要的用户信息，请求路径: {}", requestURI);
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            httpResponse.setContentType("application/json; charset=UTF-8");
            httpResponse.getWriter().write("{\"code\":401,\"message\":\"令牌中缺少用户信息\",\"data\":null}");
            return;
        }
        
        // 设置用户信息到请求属性中
        cachedRequest.setAttribute("userId", userId);
        cachedRequest.setAttribute("username", username);
        cachedRequest.setAttribute("role", role);
        cachedRequest.setAttribute("authStatus", authStatus);
        
        logger.debug("JWTFilter已设置请求属性 - userId: {}, username: {}, role: {}, authStatus: {}", 
                cachedRequest.getAttribute("userId"), 
                cachedRequest.getAttribute("username"), 
                cachedRequest.getAttribute("role"), 
                cachedRequest.getAttribute("authStatus"));
        
        logger.info("JWT认证成功，用户ID: {}, 用户名: {}, 角色: {}, 请求路径: {}", userId, username, role, requestURI);
        logger.info("请求URI是否包含'/api/messages/announcement': {}", requestURI.contains("/api/messages/announcement"));
        
        // 角色权限验证：公告管理API只允许物业管理员和系统管理员访问
        if (requestURI.contains("/api/messages/announcement")) {
            logger.info("正在验证公告管理API的访问权限");
            logger.info("当前角色值: {}, intValue(): {}", role, role.intValue());
            logger.info("角色比较: role.intValue() != 2 ? {}, role.intValue() != 4 ? {}", 
                      role.intValue() != 2, role.intValue() != 4);
            
            // 物业管理员(2)和系统管理员(4)有权限访问
            if (role.intValue() != 2 && role.intValue() != 4) {
                logger.error("用户角色无权限访问此API，用户ID: {}, 角色: {}, 请求路径: {}", userId, role, requestURI);
                httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
                httpResponse.setContentType("application/json; charset=UTF-8");
                httpResponse.getWriter().write("{\"code\":403,\"message\":\"您没有权限执行此操作\",\"data\":null}");
                return;
            } else {
                logger.info("用户角色有权限访问此API，用户ID: {}, 角色: {}, 请求路径: {}", userId, role, requestURI);
            }
        }
        
        // 继续处理请求
        chain.doFilter(cachedRequest, response);
    }

    @Override
    public void destroy() {
        logger.info("JWTFilter销毁");
    }
    
    /**
     * 检查路径是否需要排除认证
     * @param requestURI 请求路径
     * @return 是否需要排除
     */
    private boolean isExcludedPath(String requestURI) {
        // 移除可能的上下文路径前缀，只检查相对路径
        String relativePath = requestURI;
        logger.debug("原始请求路径: {}", requestURI);
        
        // 确保relativePath以/api/开头
        if (requestURI.contains("/api/")) {
            int apiIndex = requestURI.indexOf("/api/");
            relativePath = requestURI.substring(apiIndex);
            logger.debug("相对路径: {}", relativePath);
        }
        
        // 检查是否匹配排除路径
        for (String path : EXCLUDE_PATHS) {
            logger.debug("检查排除路径: {}, 当前相对路径: {}", path, relativePath);
            
            // 精确匹配
            if (relativePath.equals(path)) {
                logger.debug("路径精确匹配，跳过认证");
                return true;
            }
            
            // 处理活动路径的特殊情况
            // /api/activities/{id} - 活动详情不需要认证
            // /api/activities/{id}/sign - 活动报名需要认证
            if (path.equals("/api/activities") && relativePath.startsWith("/api/activities/")) {
                // 检查是否是活动详情路径（只有一个ID参数）
                String[] parts = relativePath.split("/");
                if (parts.length == 4 && isNumeric(parts[3])) {
                    logger.debug("活动详情路径，跳过认证");
                    return true;
                }
            }
        }
        
        logger.debug("路径不匹配，需要认证");
        return false;
    }
    
    /**
     * 检查字符串是否为数字
     * @param str 字符串
     * @return 是否为数字
     */
    private boolean isNumeric(String str) {
        if (str == null) {
            return false;
        }
        try {
            Long.parseLong(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}