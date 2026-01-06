package com.smartcommunity.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcommunity.dao.OperationLogDAO;
import com.smartcommunity.dao.UserDAO;
import com.smartcommunity.dao.impl.OperationLogDAOImpl;
import com.smartcommunity.dao.impl.UserDAOImpl;
import com.smartcommunity.model.OperationLog;
import com.smartcommunity.model.User;
import com.smartcommunity.servlet.BaseServlet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 请求日志过滤器
 * 用于记录用户的操作日志
 */
public class LogFilter implements Filter {
    private static final Logger logger = LogManager.getLogger(LogFilter.class);
    private OperationLogDAO operationLogDAO;
    private UserDAO userDAO;
    private ObjectMapper objectMapper;
    private ExecutorService executorService;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("LogFilter初始化");
        operationLogDAO = new OperationLogDAOImpl();
        userDAO = new UserDAOImpl();
        objectMapper = new ObjectMapper();
        // 创建线程池用于异步记录日志
        executorService = Executors.newFixedThreadPool(5);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String method = httpRequest.getMethod();

        // 记录请求开始时间
        long startTime = System.currentTimeMillis();

        // 包装请求以缓存请求体
        CachedRequestBodyHttpServletRequest cachedRequest;
        if (httpRequest instanceof CachedRequestBodyHttpServletRequest) {
            // 如果请求已经被包装过，直接使用
            cachedRequest = (CachedRequestBodyHttpServletRequest) httpRequest;
        } else {
            // 否则创建新的包装对象
            cachedRequest = new CachedRequestBodyHttpServletRequest(httpRequest);
        }

        // 在主线程中提前获取请求参数，避免异步访问时的并发问题
        String requestParams = getRequestParams(cachedRequest);
        String clientIp = getClientIp(cachedRequest);
        String requestUri = cachedRequest.getRequestURI();
        String requestMethod = cachedRequest.getMethod();
        String operationContent = buildOperationContent(cachedRequest);
        
        try {
            // 继续执行过滤器链
            chain.doFilter(cachedRequest, response);

            // 记录成功的操作
            logOperation(cachedRequest, startTime, OperationLog.STATUS_SUCCESS, null, 
                       requestParams, clientIp, requestUri, requestMethod, operationContent);
        } catch (Exception e) {
            // 记录失败的操作
            logOperation(cachedRequest, startTime, OperationLog.STATUS_FAILURE, e.getMessage(),
                       requestParams, clientIp, requestUri, requestMethod, operationContent);
            throw e;
        }
    }

    @Override
    public void destroy() {
        logger.info("LogFilter销毁");
        // 关闭线程池
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }

    /**
     * 记录操作日志
     *
     * @param request      HTTP请求
     * @param startTime    请求开始时间
     * @param status       操作状态
     * @param errorMessage 错误信息
     * @param requestParams 请求参数
     * @param clientIp    客户端IP
     * @param requestUri  请求URI
     * @param requestMethod 请求方法
     * @param operationContent 操作内容
     */
    private void logOperation(HttpServletRequest request, long startTime, Integer status, String errorMessage,
                          String requestParams, String clientIp, String requestUri, String requestMethod, String operationContent) {
        executorService.submit(() -> {
            java.sql.Connection conn = null;
            try {
                // 创建操作日志对象
                OperationLog log = new OperationLog();

                // 获取用户信息
                BaseServlet baseServlet = new BaseServlet() {};
                Long userId = baseServlet.getCurrentUserId(request);
                String userName = "匿名用户";

                if (userId != null) {
                    // 获取新连接查询用户信息
                    java.sql.Connection userConn = null;
                    try {
                        userConn = com.smartcommunity.utils.DBUtil.getConnection();
                        if (userConn != null) {
                            User user = userDAO.selectById(userConn, userId);
                            if (user != null) {
                                userName = user.getUsername();
                            }
                        } else {
                            logger.error("获取用户查询连接失败: 连接为null");
                        }
                    } finally {
                        // 确保用户查询连接关闭
                        if (userConn != null) {
                            try {
                                com.smartcommunity.utils.DBUtil.closeConnection(userConn);
                            } catch (Exception e) {
                                logger.error("关闭用户查询连接失败: {}", e.getMessage(), e);
                            }
                        }
                    }
                }

                // 设置日志属性（使用预先获取的参数）
                log.setUserId(userId);
                log.setUserName(userName);
                log.setOperationType(mapMethodToOperationType(requestMethod));
                log.setOperationContent(operationContent);
                log.setRequestUrl(requestUri);
                log.setRequestMethod(requestMethod);
                log.setRequestParams(requestParams);
                log.setClientIp(clientIp);
                log.setStatus(status);
                log.setErrorMessage(errorMessage);

                // 保存日志到数据库
                conn = com.smartcommunity.utils.DBUtil.getConnection();
                if (conn != null) {
                    operationLogDAO.insert(conn, log);
                    logger.debug("操作日志记录成功: {}", log);
                } else {
                    logger.error("获取日志插入连接失败: 连接为null");
                }
            } catch (Exception e) {
                logger.error("记录操作日志失败: {}", e.getMessage(), e);
            } finally {
                // 确保连接关闭
                if (conn != null) {
                    try {
                        com.smartcommunity.utils.DBUtil.closeConnection(conn);
                    } catch (Exception e) {
                        logger.error("关闭数据库连接失败: {}", e.getMessage(), e);
                    }
                }
            }
        });
    }

    /**
     * 将HTTP方法映射到操作类型
     *
     * @param method HTTP方法
     * @return 操作类型
     */
    private String mapMethodToOperationType(String method) {
        if (method == null) {
            return OperationLog.OPERATION_TYPE_OTHER;
        }
        switch (method) {
            case "GET":
                return OperationLog.OPERATION_TYPE_SELECT;
            case "POST":
                return OperationLog.OPERATION_TYPE_INSERT;
            case "PUT":
            case "PATCH":
                return OperationLog.OPERATION_TYPE_UPDATE;
            case "DELETE":
                return OperationLog.OPERATION_TYPE_DELETE;
            default:
                return OperationLog.OPERATION_TYPE_OTHER;
        }
    }

    /**
     * 构建操作内容描述
     *
     * @param request HTTP请求
     * @return 操作内容描述
     */
    private String buildOperationContent(HttpServletRequest request) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        
        // 添加空值检查
        if (method == null) {
            method = "未知方法";
        }
        if (uri == null) {
            uri = "未知路径";
        }

        StringBuilder content = new StringBuilder();
        content.append("用户执行了 ").append(method).append(" 请求到 ").append(uri);

        // 根据不同的请求路径生成更详细的描述
        if (uri.contains("/api/users/login")) {
            content.append(" (用户登录)");
        } else if (uri.contains("/api/users/register")) {
            content.append(" (用户注册)");
        } else if (uri.contains("/api/property-fees/pay")) {
            content.append(" (缴纳物业费)");
        } else if (uri.contains("/api/carparks")) {
            if ("POST".equals(method)) {
                content.append(" (创建停车位)");
            } else if ("PUT".equals(method)) {
                content.append(" (更新停车位)");
            } else if ("DELETE".equals(method)) {
                content.append(" (删除停车位)");
            } else {
                content.append(" (查询停车位)");
            }
        }

        return content.toString();
    }

    /**
     * 获取请求参数
     *
     * @param request HTTP请求
     * @return 请求参数（JSON格式）
     */
    private String getRequestParams(HttpServletRequest request) {
        try {
            String method = request.getMethod();
            if (method != null && method.equals("GET")) {
                // 获取GET参数
                Map<String, String[]> paramMap = request.getParameterMap();
                return objectMapper.writeValueAsString(paramMap);
            } else {
                // 获取POST/PUT等请求体参数
                if (request instanceof CachedRequestBodyHttpServletRequest) {
                    // 直接从缓存的请求中获取请求体
                    return ((CachedRequestBodyHttpServletRequest) request).getRequestBodyAsString();
                } else {
                    // 传统方式读取
                    StringBuilder sb = new StringBuilder();
                    try (BufferedReader reader = request.getReader()) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            sb.append(line);
                        }
                    }
                    return sb.toString();
                }
            }
        } catch (Exception e) {
            logger.error("获取请求参数失败: {}", e.getMessage(), e);
            return "";
        }
    }

    /**
     * 获取客户端真实IP地址
     *
     * @param request HTTP请求
     * @return 客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 如果是IPv6地址，只取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}