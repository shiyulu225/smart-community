package com.smartcommunity.servlet;

import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.model.User;
import com.smartcommunity.service.UserService;
import com.smartcommunity.service.impl.UserServiceImpl;
import com.smartcommunity.utils.JWTUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.annotation.WebServlet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.sql.SQLException;
import java.util.List;

/**
 * 用户中心模块的Servlet，提供RESTful API接口
 */
// 使用注解配置Servlet映射
@WebServlet(name = "UserServlet", urlPatterns = {"/api/user/*", "/api/users/*"})
public class UserServlet extends BaseServlet {
    private static final Logger logger = LogManager.getLogger(UserServlet.class);
    private UserService userService = new UserServiceImpl();

    /**
     * 用户注册
     * POST /api/users/register
     */
    protected void register(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 读取并日志请求体
            String requestBody;
            if (request instanceof com.smartcommunity.filter.CachedRequestBodyHttpServletRequest) {
                requestBody = ((com.smartcommunity.filter.CachedRequestBodyHttpServletRequest) request).getRequestBodyAsString();
            } else {
                StringBuilder sb = new StringBuilder();
                try (BufferedReader reader = request.getReader()) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                }
                requestBody = sb.toString();
            }
            logger.info("注册请求体: {}", requestBody);
            
            User user = parseRequestBody(request, User.class);
            logger.info("解析后的用户对象: {}", user);
            
            Long userId = userService.register(user);
            logger.info("注册成功，用户ID: {}", userId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("message", "注册成功");
            result.put("userId", userId);
            success(response, result);
        } catch (SQLException e) {
            logger.error("用户注册失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("用户注册异常: " + e.getMessage(), e);
            // 输出完整的堆栈跟踪
            java.io.StringWriter sw = new java.io.StringWriter();
            java.io.PrintWriter pw = new java.io.PrintWriter(sw);
            e.printStackTrace(pw);
            logger.error("完整异常信息: {}", sw.toString());
            error(response, "注册失败，请稍后重试");
        }
    }

    /**
     * 用户登录
     * POST /api/users/login
     */
    protected void login(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            logger.info("===== login方法开始执行 =====");
            logger.info("请求方法: {}", request.getMethod());
            logger.info("请求URI: {}", request.getRequestURI());
            logger.info("请求路径: {}", request.getServletPath());
            logger.info("Content-Type: {}", request.getContentType());
            
            // 读取并日志请求体
            String requestBody;
            if (request instanceof com.smartcommunity.filter.CachedRequestBodyHttpServletRequest) {
                requestBody = ((com.smartcommunity.filter.CachedRequestBodyHttpServletRequest) request).getRequestBodyAsString();
            } else {
                StringBuilder sb = new StringBuilder();
                try (BufferedReader reader = request.getReader()) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                }
                requestBody = sb.toString();
            }
            logger.info("登录请求体: {}", requestBody);
            
            User loginUser = parseRequestBody(request, User.class);
            // 获取客户端IP地址
            String lastLoginIp = request.getRemoteAddr();
            User user = userService.login(loginUser.getUsername(), loginUser.getPassword(), lastLoginIp);
            
            // 生成JWT令牌
            String token = JWTUtil.generateToken(user);
            
            // 清除敏感信息
            user.setPassword(null);
            user.setSalt(null);
            
            // 构造响应数据
            Map<String, Object> data = new HashMap<>();
            data.put("user", user);
            data.put("token", token);
            
            success(response, data);
        } catch (SQLException e) {
            logger.error("用户登录失败: " + e.getMessage(), e);
            unauthorized(response, e.getMessage());
        } catch (Exception e) {
            logger.error("用户登录异常: " + e.getMessage(), e);
            // 开发环境返回详细错误信息以便调试
            error(response, "登录失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户信息
     * GET /api/users/{id}
     */
    protected void getUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getIdFromPath(request);
            if (userId == null) {
                badRequest(response, "无效的用户ID");
                return;
            }
            User user = userService.getUserById(userId);
            if (user == null) {
                notFound(response, "用户不存在");
                return;
            }
            user.setPassword(null);
            user.setSalt(null);
            success(response, user);
        } catch (SQLException e) {
            logger.error("获取用户信息失败: " + e.getMessage(), e);
            error(response, "获取用户信息失败");
        }
    }

    /**
     * 获取当前登录用户信息
     * GET /api/users/me
     */
    protected void getCurrentUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 直接从请求属性获取userId
            Object userIdAttr = request.getAttribute("userId");
            Long userId = userIdAttr != null ? (Long) userIdAttr : null;
            logger.debug("getCurrentUser: 直接从请求属性获取到的userId = {}", userId);
            
            // 对比BaseServlet的getCurrentUserId方法返回值
            Long userIdFromBaseServlet = getCurrentUserId(request);
            logger.debug("getCurrentUser: 从BaseServlet.getCurrentUserId获取到的userId = {}", userIdFromBaseServlet);
            
            if (userId == null) {
                logger.warn("getCurrentUser: userId为null");
                unauthorized(response, "用户未登录");
                return;
            }

            User user = userService.getUserById(userId);
            logger.debug("getCurrentUser: 调用userService.getUserById({})返回的用户 = {}", userId, user);

            if (user == null) {
                logger.warn("getCurrentUser: 未找到用户，userId = {}", userId);
                notFound(response, "用户不存在");
                return;
            }

            // 清空敏感信息
            user.setPassword(null);
            user.setSalt(null);
            logger.debug("getCurrentUser: 最终返回的用户信息 = {}", user);
            success(response, user);
        } catch (SQLException e) {
            logger.error("获取当前用户信息失败: " + e.getMessage(), e);
            error(response, "获取当前用户信息失败");
        }
    }

    /**
     * 更新用户信息
     * PUT /api/users/{id}
     */
    protected void updateUser(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        try {
            Long userId = getIdFromPath(request);
            if (userId == null) {
                badRequest(response, "无效的用户ID");
                return;
            }
            User user = parseRequestBody(request, User.class);
            user.setId(userId);
            boolean result = userService.updateUser(user);
            if (result) {
                success(response, "用户信息更新成功");
            } else {
                error(response, "用户信息更新失败");
            }
        } catch (SQLException e) {
            logger.error("更新用户信息失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        }
    }

    /**
     * 实名认证申请
     * POST /api/users/{id}/auth
     */
    protected void applyRealNameAuth(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        try {
            Long userId = getIdFromPath(request);
            if (userId == null) {
                badRequest(response, "无效的用户ID");
                return;
            }
            User authInfo = parseRequestBody(request, User.class);
            boolean result = userService.applyRealNameAuth(userId, authInfo.getRealName(), authInfo.getIdCard());
            if (result) {
                success(response, "实名认证申请已提交，请等待审核");
            } else {
                error(response, "实名认证申请失败");
            }
        } catch (SQLException e) {
            logger.error("实名认证申请失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        }
    }

    /**
     * 修改密码
     * POST /api/users/{id}/password
     */
    protected void changePassword(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        try {
            Long userId = getIdFromPath(request);
            if (userId == null) {
                badRequest(response, "无效的用户ID");
                return;
            }
            Map<String, String> passwordInfo = parseRequestBody(request, Map.class);
            String oldPassword = passwordInfo.get("oldPassword");
            String newPassword = passwordInfo.get("newPassword");
            if (oldPassword == null || newPassword == null) {
                badRequest(response, "请提供旧密码和新密码");
                return;
            }
            boolean result = userService.changePassword(userId, oldPassword, newPassword);
            if (result) {
                success(response, "密码修改成功");
            } else {
                badRequest(response, "密码修改失败");
            }
        } catch (SQLException e) {
            logger.error("修改密码失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        }
    }

    /**
     * 重置密码
     * POST /api/users/{id}/reset
     */
    protected void resetPassword(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        try {
            Long userId = getIdFromPath(request);
            if (userId == null) {
                badRequest(response, "无效的用户ID");
                return;
            }
            Map<String, String> passwordInfo = parseRequestBody(request, Map.class);
            String newPassword = passwordInfo.get("newPassword");
            if (newPassword == null) {
                badRequest(response, "请提供新密码");
                return;
            }
            boolean result = userService.resetPassword(userId, newPassword);
            if (result) {
                success(response, "密码重置成功");
            } else {
                badRequest(response, "密码重置失败");
            }
        } catch (SQLException e) {
            logger.error("重置密码失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        }
    }

    /**
     * 更新用户状态（封禁/解禁）
     * PUT /api/users/{id}/status
     */
    protected void updateUserStatus(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        try {
            Long userId = getIdFromPath(request);
            if (userId == null) {
                badRequest(response, "无效的用户ID");
                return;
            }
            Map<String, Integer> statusInfo = parseRequestBody(request, Map.class);
            Integer status = statusInfo.get("status");
            if (status == null) {
                badRequest(response, "请提供用户状态");
                return;
            }
            boolean result = userService.updateUserStatus(userId, status);
            if (result) {
                Map<String, Object> resultMap = new HashMap<>();
                resultMap.put("message", "用户状态更新成功");
                success(response, resultMap);
            } else {
                error(response, "用户状态更新失败");
            }
        } catch (SQLException e) {
            logger.error("更新用户状态失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        }
    }

    /**
     * 获取所有居民用户
     * GET /api/user/residents
     */
    protected void getAllResidents(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 获取分页和搜索参数
            int page = Integer.parseInt(request.getParameter("page") != null ? request.getParameter("page") : "1");
            int pageSize = Integer.parseInt(request.getParameter("pageSize") != null ? request.getParameter("pageSize") : "10");
            String searchKey = request.getParameter("search") != null ? request.getParameter("search") : "";
            
            List<User> residents;
            if (!searchKey.isEmpty()) {
                residents = userService.searchResidents(searchKey);
            } else {
                residents = userService.getAllResidents();
            }
            
            // 清除敏感信息
            residents.forEach(user -> {
                user.setPassword(null);
                user.setSalt(null);
            });
            
            // 构建分页响应
            int total = residents.size();
            int startIndex = (page - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, total);
            List<User> paginatedResidents = residents.subList(startIndex, endIndex);
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("residents", paginatedResidents);
            responseData.put("total", total);
            responseData.put("page", page);
            responseData.put("pageSize", pageSize);
            
            success(response, responseData);
        } catch (SQLException e) {
            logger.error("查询居民用户失败: " + e.getMessage(), e);
            error(response, "查询失败");
        }
    }

    /**
     * 获取所有物业管理员
     * GET /api/users/properties
     */
    protected void getAllPropertyAdmins(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            List<User> propertyAdmins = userService.getAllPropertyAdmins();
            // 清除敏感信息
            propertyAdmins.forEach(user -> {
                user.setPassword(null);
                user.setSalt(null);
            });
            success(response, propertyAdmins);
        } catch (SQLException e) {
            logger.error("查询物业管理员失败: " + e.getMessage(), e);
            error(response, "查询失败");
        }
    }

    /**
     * 获取所有服务商
     * GET /api/users/providers
     */
    protected void getAllServiceProviders(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            List<User> serviceProviders = userService.getAllServiceProviders();
            // 清除敏感信息
            serviceProviders.forEach(user -> {
                user.setPassword(null);
                user.setSalt(null);
            });
            success(response, serviceProviders);
        } catch (SQLException e) {
            logger.error("查询服务商失败: " + e.getMessage(), e);
            error(response, "查询失败");
        }
    }

    /**
     * 根据房间号查询居民
     * GET /api/users/residents/room
     */
    protected void getResidentByRoom(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String buildingNo = request.getParameter("buildingNo");
            String unitNo = request.getParameter("unitNo");
            String roomNo = request.getParameter("roomNo");
            if (buildingNo == null || unitNo == null || roomNo == null) {
                badRequest(response, "请提供楼栋号、单元号和房间号");
                return;
            }
            User resident = userService.getResidentByRoom(buildingNo, unitNo, roomNo);
            if (resident != null) {
                resident.setPassword(null);
                resident.setSalt(null);
                success(response, resident);
            } else {
                notFound(response, "未找到该房间的居民信息");
            }
        } catch (SQLException e) {
            logger.error("根据房间号查询居民失败: " + e.getMessage(), e);
            error(response, "查询失败");
        }
    }

    /**
     * 根据服务类型查询服务商
     * GET /api/users/providers/type
     */
    protected void getServiceProvidersByType(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String serviceType = request.getParameter("serviceType");
            if (serviceType == null) {
                badRequest(response, "请提供服务类型");
                return;
            }
            List<User> providers = userService.getServiceProvidersByType(serviceType);
            // 清除敏感信息
            providers.forEach(user -> {
                user.setPassword(null);
                user.setSalt(null);
            });
            success(response, providers);
        } catch (SQLException e) {
            logger.error("根据服务类型查询服务商失败: " + e.getMessage(), e);
            error(response, "查询失败");
        }
    }

    /**
     * 检查用户名是否可用
     * GET /api/users/checkUsername
     */
    protected void checkUsername(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String username = request.getParameter("username");
            if (username == null || username.isEmpty()) {
                badRequest(response, "请提供用户名");
                return;
            }
            boolean exists = userService.isUsernameExists(username);
            Map<String, Boolean> result = new HashMap<>();
            result.put("available", !exists);
            success(response, result);
        } catch (SQLException e) {
            logger.error("检查用户名失败: " + e.getMessage(), e);
            error(response, "检查用户名失败");
        }
    }

    /**
     * 检查手机号是否可用
     * GET /api/users/checkPhone
     */
    protected void checkPhone(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String phone = request.getParameter("phone");
            if (phone == null || phone.isEmpty()) {
                badRequest(response, "请提供手机号");
                return;
            }
            boolean exists = userService.isPhoneExists(phone);
            Map<String, Boolean> result = new HashMap<>();
            result.put("available", !exists);
            success(response, result);
        } catch (SQLException e) {
            logger.error("检查手机号失败: " + e.getMessage(), e);
            error(response, "检查手机号失败");
        }
    }

    /**
     * 获取所有用户
     * GET /api/users/all
     */
    protected void getAllUsers(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            System.out.println("--- 进入getAllUsers方法 --- ");
            // 检查用户权限，只有管理员或物业管理员可以访问
            Integer currentUserRole = (Integer) request.getAttribute("role");
            System.out.println("当前用户角色: " + currentUserRole);
            System.out.println("User.ROLE_ADMIN: " + User.ROLE_ADMIN + ", User.ROLE_PROPERTY: " + User.ROLE_PROPERTY);
            
            // 打印所有请求属性，以便调试
            Enumeration<String> attributeNames = request.getAttributeNames();
            while (attributeNames.hasMoreElements()) {
                String name = attributeNames.nextElement();
                Object value = request.getAttribute(name);
                System.out.println("请求属性 - " + name + ": " + value);
            }
            
            if (currentUserRole == null || (currentUserRole != User.ROLE_ADMIN && currentUserRole != User.ROLE_PROPERTY)) {
                System.out.println("用户权限检查失败 - 角色: " + currentUserRole + ", 要求角色: " + User.ROLE_ADMIN + "或" + User.ROLE_PROPERTY);
                forbidden(response, "无权限访问用户列表");
                return;
            }
            
            List<User> users = userService.getAllUsers();
            
            // 清除敏感信息
            users.forEach(user -> {
                user.setPassword(null);
                user.setSalt(null);
            });
            
            success(response, users);
        } catch (SQLException e) {
            logger.error("获取用户列表失败: " + e.getMessage(), e);
            error(response, "获取用户列表失败");
        }
    }

    /**
     * 刷新JWT令牌
     * POST /api/users/refreshToken
     */
    protected void refreshToken(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            logger.info("===== refreshToken方法开始执行 =====");
            logger.info("请求方法: {}", request.getMethod());
            logger.info("请求URI: {}", request.getRequestURI());
            
            // 读取请求体
            String requestBody;
            if (request instanceof com.smartcommunity.filter.CachedRequestBodyHttpServletRequest) {
                requestBody = ((com.smartcommunity.filter.CachedRequestBodyHttpServletRequest) request).getRequestBodyAsString();
            } else {
                StringBuilder sb = new StringBuilder();
                try (BufferedReader reader = request.getReader()) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                }
                requestBody = sb.toString();
            }
            logger.info("刷新令牌请求体: {}", requestBody);
            
            // 解析请求体获取旧令牌
            Map<String, String> requestData = parseRequestBody(request, Map.class);
            String oldToken = requestData.get("token");
            
            if (oldToken == null) {
                logger.error("刷新令牌失败: 未提供令牌");
                badRequest(response, "请提供要刷新的令牌");
                return;
            }
            
            // 使用JWTUtil刷新令牌
            String newToken = JWTUtil.refreshToken(oldToken);
            
            if (newToken == null) {
                logger.error("刷新令牌失败: 无效的令牌");
                unauthorized(response, "无效的令牌");
                return;
            }
            
            // 构造响应数据
            Map<String, Object> data = new HashMap<>();
            data.put("token", newToken);
            data.put("message", "令牌刷新成功");
            
            logger.info("刷新令牌成功");
            success(response, data);
        } catch (Exception e) {
            logger.error("刷新令牌失败: " + e.getMessage(), e);
            error(response, "刷新令牌失败: " + e.getMessage());
        }
    }

}