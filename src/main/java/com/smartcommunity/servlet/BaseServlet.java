package com.smartcommunity.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.smartcommunity.model.ApiResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.text.SimpleDateFormat;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RESTful API的Servlet基类
 * 封装了JSON序列化/反序列化、错误处理等通用功能
 */
public abstract class BaseServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(BaseServlet.class);
    protected ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        super.init();
        objectMapper = new ObjectMapper();
        // 配置Jackson忽略未知字段
        objectMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        // 配置允许将字符串转换为数字
        objectMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS, true);
        objectMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.USE_LONG_FOR_INTS, true);
        objectMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);
        objectMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.READ_ENUMS_USING_TO_STRING, true);
        // 配置允许将字符串转换为基本类型
        objectMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.ACCEPT_EMPTY_ARRAY_AS_NULL_OBJECT, true);
        objectMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.ACCEPT_FLOAT_AS_INT, true);
        objectMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.USE_LONG_FOR_INTS, true);
        objectMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);
        // 配置日期格式，支持多种格式以兼容前端datetime-local和其他可能的格式
        // 注册JDK日期模块
        com.fasterxml.jackson.databind.module.SimpleModule dateModule = new com.fasterxml.jackson.databind.module.SimpleModule();
        
        // 自定义日期反序列化器，支持带或不带秒数的格式
        dateModule.addDeserializer(java.util.Date.class, new com.fasterxml.jackson.databind.JsonDeserializer<java.util.Date>() {
            @Override
            public java.util.Date deserialize(com.fasterxml.jackson.core.JsonParser p, com.fasterxml.jackson.databind.DeserializationContext ctxt) throws java.io.IOException {
                String dateStr = p.getText();
                if (dateStr == null || dateStr.isEmpty()) {
                    return null;
                }
                
                // 尝试多种日期格式
                String[] formats = {
                    "yyyy-MM-dd'T'HH:mm:ss",
                    "yyyy-MM-dd'T'HH:mm",
                    "yyyy-MM-dd HH:mm:ss",
                    "yyyy-MM-dd HH:mm"
                };
                
                for (String format : formats) {
                    try {
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(format);
                        sdf.setTimeZone(java.util.TimeZone.getTimeZone("GMT+8"));
                        return sdf.parse(dateStr);
                    } catch (java.text.ParseException e) {
                        // 尝试下一种格式
                    }
                }
                
                // 如果所有格式都失败，抛出异常
                throw new java.io.IOException("无法解析日期: " + dateStr + ", 支持的格式: yyyy-MM-dd'T'HH:mm:ss, yyyy-MM-dd'T'HH:mm, yyyy-MM-dd HH:mm:ss, yyyy-MM-dd HH:mm");
            }
        });
        
        // 配置默认日期序列化格式
        java.text.SimpleDateFormat defaultSdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        defaultSdf.setTimeZone(java.util.TimeZone.getTimeZone("GMT+8"));
        
        dateModule.addSerializer(java.util.Date.class, new com.fasterxml.jackson.databind.JsonSerializer<java.util.Date>() {
            @Override
            public void serialize(java.util.Date value, com.fasterxml.jackson.core.JsonGenerator gen, com.fasterxml.jackson.databind.SerializerProvider serializers) throws java.io.IOException {
                gen.writeString(defaultSdf.format(value));
            }
        });
        
        objectMapper.registerModule(dateModule);
        // 配置空列表序列化为[]而不是{}
        objectMapper.configure(com.fasterxml.jackson.databind.SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        
        // 自定义字符串反序列化器，将空字符串转换为null
        objectMapper.registerModule(new com.fasterxml.jackson.databind.module.SimpleModule() {
            private static final long serialVersionUID = 1L;
            {
                addDeserializer(String.class, new com.fasterxml.jackson.databind.JsonDeserializer<String>() {
                    @Override
                    public String deserialize(com.fasterxml.jackson.core.JsonParser p, com.fasterxml.jackson.databind.DeserializationContext ctxt) throws java.io.IOException {
                        String value = p.getText();
                        return value != null && value.trim().isEmpty() ? null : value;
                    }
                });
            }
        });
        
        logger.info("BaseServlet初始化完成");
    }

    /**
     * 将对象转换为JSON并写入响应
     *
     * @param response HttpServletResponse
     * @param status   HTTP状态码
     * @param data     响应数据
     * @throws IOException IOException
     */
    protected void writeJson(HttpServletResponse response, int status, Object data) throws IOException {
        // 检查响应是否已经被提交
        if (response.isCommitted()) {
            logger.error("响应已经提交，无法写入JSON数据");
            return;
        }
        
        // 重置响应
        response.reset();
        
        // 设置响应头
        response.setStatus(status);
        response.setContentType("application/json; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        
        PrintWriter out = null;
        try {
            out = response.getWriter();
            
            // 创建ApiResponse对象
            ApiResponse<?> apiResponse;
            if (data instanceof ApiResponse) {
                apiResponse = (ApiResponse<?>) data;
            } else {
                apiResponse = ApiResponse.success(data);
            }
            
            // 使用objectMapper序列化ApiResponse
            String json = objectMapper.writeValueAsString(apiResponse);
            logger.info("响应JSON: {}", json);
            
            out.write(json);
            out.flush();
            logger.info("JSON数据已成功写入响应流");
        } catch (Exception e) {
            logger.error("写入响应数据失败: " + e.getMessage(), e);
            if (!response.isCommitted()) {
                response.reset();
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("application/json; charset=UTF-8");
                response.setCharacterEncoding("UTF-8");
                PrintWriter errorOut = response.getWriter();
                errorOut.write("{\"code\": 500, \"message\": \"服务器内部错误: " + e.getMessage().replaceAll("\\\"", "'").replaceAll("[\\r\\n]", " ") + "}");
                errorOut.flush();
            }
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (Exception e) {
                    logger.error("关闭PrintWriter失败: " + e.getMessage(), e);
                }
            }
        }
    }

    /**
     * 将ApiResponse对象写入响应
     *
     * @param response HttpServletResponse
     * @param apiResponse ApiResponse
     * @throws IOException IOException
     */
    protected void writeJson(HttpServletResponse response, ApiResponse<?> apiResponse) throws IOException {
        int status = apiResponse.getCode() == 200 ? HttpServletResponse.SC_OK : 
                     apiResponse.getCode() == 400 ? HttpServletResponse.SC_BAD_REQUEST :
                     apiResponse.getCode() == 401 ? HttpServletResponse.SC_UNAUTHORIZED :
                     apiResponse.getCode() == 403 ? HttpServletResponse.SC_FORBIDDEN :
                     apiResponse.getCode() == 404 ? HttpServletResponse.SC_NOT_FOUND :
                     HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
        
        writeJson(response, status, apiResponse);
    }

    /**
     * 解析请求体为指定类型的对象
     *
     * @param request HttpServletRequest
     * @param clazz   目标类
     * @param <T>     泛型类型
     * @return 解析后的对象
     * @throws IOException IOException
     * @throws ServletException ServletException
     */
    protected <T> T parseRequestBody(HttpServletRequest request, Class<T> clazz) throws IOException, ServletException {
        // 确保objectMapper已经初始化
        if (objectMapper == null) {
            init(); // 调用init方法初始化objectMapper，确保配置了多种日期格式支持
        }
        
        String requestBody;
        if (request instanceof com.smartcommunity.filter.CachedRequestBodyHttpServletRequest) {
            // 使用缓存的请求体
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
        
        // 检查请求体是否为空或只包含空白字符
        if (requestBody == null || requestBody.trim().isEmpty()) {
            return objectMapper.readValue("{}", clazz);
        }
        
        return objectMapper.readValue(requestBody, clazz);
    }

    /**
     * 解析请求体为指定类型的List
     *
     * @param request HttpServletRequest
     * @param listClass 列表类
     * @param elementClass 元素类
     * @param <T> 泛型类型
     * @return 解析后的List
     * @throws IOException IOException
     * @throws ServletException ServletException
     */
    protected <T> List<T> parseRequestBody(HttpServletRequest request, Class<List> listClass, Class<T> elementClass) throws IOException, ServletException {
        // 确保objectMapper已经初始化
        if (objectMapper == null) {
            init(); // 调用init方法初始化objectMapper，确保配置了多种日期格式支持
        }
        
        String requestBody;
        if (request instanceof com.smartcommunity.filter.CachedRequestBodyHttpServletRequest) {
            // 使用缓存的请求体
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
        return objectMapper.readValue(requestBody, objectMapper.getTypeFactory().constructParametricType(List.class, elementClass));
    }

    /**
     * 获取请求参数Map
     *
     * @param request HttpServletRequest
     * @return Map<String, String>
     */
    protected Map<String, String> getRequestParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        Enumeration<String> parameterNames = request.getParameterNames();
        while (parameterNames.hasMoreElements()) {
            String name = parameterNames.nextElement();
            params.put(name, request.getParameter(name));
        }
        return params;
    }

    /**
     * 处理成功响应
     *
     * @param response HttpServletResponse
     * @param data     响应数据
     * @throws IOException IOException
     */
    protected void success(HttpServletResponse response, Object data) throws IOException {
        // 检查data是否已经是ApiResponse类型，避免双重包装
        if (data instanceof ApiResponse) {
            writeJson(response, (ApiResponse<?>) data);
        } else {
            writeJson(response, ApiResponse.success(data));
        }
    }

    /**
     * 处理成功响应（无数据）
     *
     * @param response HttpServletResponse
     * @throws IOException IOException
     */
    protected void success(HttpServletResponse response) throws IOException {
        writeJson(response, ApiResponse.success());
    }

    /**
     * 处理错误响应
     *
     * @param response HttpServletResponse
     * @param code     错误码
     * @param message  错误信息
     * @throws IOException IOException
     */
    protected void error(HttpServletResponse response, int code, String message) throws IOException {
        writeJson(response, ApiResponse.error(code, message));
    }

    /**
     * 处理错误响应（默认500）
     *
     * @param response HttpServletResponse
     * @param message  错误信息
     * @throws IOException IOException
     */
    public void error(HttpServletResponse response, String message) throws IOException {
        writeJson(response, ApiResponse.error(message));
    }

    /**
     * 处理请求参数错误
     *
     * @param response HttpServletResponse
     * @param message  错误信息
     * @throws IOException IOException
     */
    protected void badRequest(HttpServletResponse response, String message) throws IOException {
        writeJson(response, ApiResponse.badRequest(message));
    }

    /**
     * 处理未认证错误
     *
     * @param response HttpServletResponse
     * @param message  错误信息
     * @throws IOException IOException
     */
    protected void unauthorized(HttpServletResponse response, String message) throws IOException {
        writeJson(response, ApiResponse.unauthorized(message));
    }

    /**
     * 处理禁止访问错误
     *
     * @param response HttpServletResponse
     * @param message  错误信息
     * @throws IOException IOException
     */
    public void forbidden(HttpServletResponse response, String message) throws IOException {
        writeJson(response, ApiResponse.forbidden(message));
    }

    /**
     * 处理资源不存在错误
     *
     * @param response HttpServletResponse
     * @param message  错误信息
     * @throws IOException IOException
     */
    protected void notFound(HttpServletResponse response, String message) throws IOException {
        writeJson(response, ApiResponse.notFound(message));
    }

    /**
     * 获取请求路径中的ID参数
     *
     * @param request HttpServletRequest
     * @return Long
     */
    protected Long getIdFromPath(HttpServletRequest request) {
        String pathInfo = request.getPathInfo();
        if (pathInfo != null && pathInfo.length() > 1) {
            // 移除开头的斜杠
            String cleanPath = pathInfo.substring(1);
            // 如果路径包含多个斜杠（如/api/activities/1/sign），只取第一个斜杠前的部分作为ID
            int slashIndex = cleanPath.indexOf('/');
            if (slashIndex > 0) {
                cleanPath = cleanPath.substring(0, slashIndex);
            }
            try {
                return Long.parseLong(cleanPath);
            } catch (NumberFormatException e) {
                logger.error("解析ID失败: " + cleanPath, e);
            }
        }
        return null;
    }

    /**
     * 从请求中获取当前用户ID（JWT认证后设置）
     *
     * @param request HttpServletRequest
     * @return Long
     */
    public Long getCurrentUserId(HttpServletRequest request) {
        // 从JWTFilter设置的request属性中获取当前登录用户的ID
        return (Long) request.getAttribute("userId");
    }

    /**
     * 处理GET请求
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String requestURI = request.getRequestURI();
        logger.debug("doGet: requestURI={}", requestURI);
        
        // 调用processRequest方法处理请求
        processRequest(request, response);
    }

    /**
     * 处理POST请求
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * 处理PUT请求
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * 处理DELETE请求
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * 处理请求，根据请求路径和方法分发到对应的处理方法
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @throws ServletException ServletException
     * @throws IOException IOException
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String requestURI = request.getRequestURI();
        String requestMethod = request.getMethod();
        
        logger.debug("请求到达: {}", requestURI);
        logger.debug("当前Servlet类: {}", getClass().getName());
        logger.debug("processRequest: requestURI={}, requestMethod={}, contextPath={}", requestURI, requestMethod, request.getContextPath());
        
        String methodName = getMethodName(request);
        logger.debug("解析到的方法名: {}", methodName);
        if (methodName == null) {
            logger.error("未找到对应的处理方法，返回404: {}", requestURI);
            notFound(response, "请求路径不正确");
            return;
        }

        try {
            // 获取当前Servlet类的Class对象
            Class<?> clazz = getClass();
            // 根据方法名获取对应的私有方法
            java.lang.reflect.Method method = clazz.getDeclaredMethod(methodName, HttpServletRequest.class, HttpServletResponse.class);
            // 设置方法可访问
            method.setAccessible(true);
            // 调用方法处理请求
            method.invoke(this, request, response);
        } catch (NoSuchMethodException e) {
            logger.error("未找到对应的处理方法: " + methodName, e);
            notFound(response, "请求路径不正确");
        } catch (Exception e) {
            logger.error("处理请求失败: " + methodName, e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 判断字符串是否为数字
     *
     * @param str String
     * @return boolean
     */
    private boolean isNumeric(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 根据请求路径获取对应的方法名
     *
     * @param request HttpServletRequest
     * @return String
     */
    private String getMethodName(HttpServletRequest request) {
        String pathInfo = request.getPathInfo();
        String requestMethod = request.getMethod();
        String requestURI = request.getRequestURI();
        String contextPath = request.getContextPath();
        
        logger.info("=== 请求开始 ===");
        logger.info("requestURI={}, contextPath={}, pathInfo={}, requestMethod={}", 
                requestURI, contextPath, pathInfo, requestMethod);
        
        // 移除上下文路径，获取相对路径
        String relativeURI;
        logger.debug("完整请求信息: requestURI={}, contextPath={}, pathInfo={}, requestMethod={}", 
                requestURI, contextPath, pathInfo, requestMethod);
        logger.debug("尝试移除上下文路径: requestURI={}, contextPath={}, requestURI.startsWith(contextPath)={}", 
                requestURI, contextPath, (contextPath != null && requestURI.startsWith(contextPath)));
        
        if (contextPath != null && !contextPath.isEmpty() && requestURI.startsWith(contextPath)) {
            logger.debug("上下文路径匹配，准备移除: contextPath长度={}", contextPath.length());
            relativeURI = requestURI.substring(contextPath.length());
            logger.debug("移除上下文路径后: relativeURI={}", relativeURI);
        } else {
            // 如果上下文路径为空或者不匹配，则直接使用请求URI
            logger.debug("上下文路径为空或不匹配，直接使用requestURI");
            relativeURI = requestURI;
        }
        
        // 确保relativeURI以/开头
        if (!relativeURI.startsWith("/")) {
            relativeURI = "/" + relativeURI;
            logger.debug("添加开头斜杠后: relativeURI={}", relativeURI);
        }
        
        logger.info("最终relativeURI={}", relativeURI);
        
        // 直接处理天气API路径，避免路径段解析问题
        if (relativeURI.equals("/api/weather") || relativeURI.equals("/api/weather/current") || 
            requestURI.endsWith("/api/weather") || requestURI.endsWith("/api/weather/current")) {
            if (requestMethod.equals("GET")) {
                return "getCurrentWeather";
            }
        }
        
        if (relativeURI.equals("/api/weather/refresh") || requestURI.endsWith("/api/weather/refresh")) {
            if (requestMethod.equals("POST")) {
                return "refreshWeather";
            }
        }
        
        // 处理获取公告详情API（必须在获取公告列表之前）
        if (requestURI.contains("/api/messages/announcement/") && requestMethod.equals("GET")) {
            String[] parts = requestURI.split("/api/messages/announcement/");
            if (parts.length > 1 && !parts[1].isEmpty()) {
                return "getAnnouncementDetail";
            }
        }
        
        // 处理公告发布API
        if (relativeURI.equals("/api/messages/announcement") || requestURI.endsWith("/api/messages/announcement")) {
            if (requestMethod.equals("POST")) {
                return "publishAnnouncement";
            } else if (requestMethod.equals("GET")) {
                return "getAnnouncements";
            }
        }
        
        // 处理测试添加公告API
        if (relativeURI.equals("/api/messages/announcement/test-add") || requestURI.endsWith("/api/messages/announcement/test-add")) {
            if (requestMethod.equals("GET")) {
                return "testAddAnnouncement";
            }
        }
        
        // 直接处理用户注册和检查API，支持单数和复数路径
        boolean isRegisterPath = requestURI.contains("/api/user/register") || requestURI.contains("/api/users/register");
        if (isRegisterPath && requestMethod.equals("POST")) {
            return "register";
        }
        
        boolean isCheckUsernamePath = requestURI.contains("/api/user/checkUsername") || requestURI.contains("/api/users/checkUsername");
        if (isCheckUsernamePath && requestMethod.equals("GET")) {
            return "checkUsername";
        }
        
        boolean isCheckPhonePath = requestURI.contains("/api/user/checkPhone") || requestURI.contains("/api/users/checkPhone");
        if (isCheckPhonePath && requestMethod.equals("GET")) {
            return "checkPhone";
        }
        if (relativeURI.equals("/api/user/residents") || requestURI.endsWith("/api/user/residents") ||
                   relativeURI.equals("/api/users/residents") || requestURI.endsWith("/api/users/residents")) {
            if (requestMethod.equals("GET")) {
                return "getAllResidents";
            }
        }
        // 添加对/api/users/all路径的处理
        if (relativeURI.equals("/api/user/all") || requestURI.endsWith("/api/user/all") ||
                   relativeURI.equals("/api/users/all") || requestURI.endsWith("/api/users/all")) {
            if (requestMethod.equals("GET")) {
                return "getAllUsers";
            }
        }
        // 直接处理登录API，使用更可靠的路径匹配方式
        boolean isLoginPath = requestURI.contains("/api/user/login") || requestURI.contains("/api/users/login");
        if (isLoginPath && requestMethod.equals("POST")) {
            return "login";
        } else if (requestURI.contains("/api/activities/") && requestURI.contains("/sign-check") && requestMethod.equals("POST")) {
            // 处理POST /api/activities/{id}/sign-check请求
            return "signCheck";
        } else if (requestURI.contains("/api/activities/") && requestURI.contains("/checkin/log") && requestMethod.equals("GET")) {
            // 处理GET /api/activities/{id}/checkin/log请求
            return "getActivityCheckinLog";
        } else if (requestURI.contains("/api/activities/") && requestURI.contains("/qrcode") && requestMethod.equals("GET")) {
            // 处理GET /api/activities/{id}/qrcode请求
            return "generateQRCode";
        } else if (requestURI.contains("/api/moments/") && requestURI.endsWith("/comments")) {
            // 处理GET /api/moments/{id}/comments请求
            if (requestMethod.equals("GET")) {
                return "getCommentsByMomentId";
            }
        } else if (relativeURI.equals("/api/moments/comment") || requestURI.endsWith("/api/moments/comment")) {
            // 处理POST /api/moments/comment请求
            if (requestMethod.equals("POST")) {
                return "addComment";
            }
        } else if (relativeURI.equals("/api/moments/like") || requestURI.endsWith("/api/moments/like")) {
            // 处理POST /api/moments/like请求
            if (requestMethod.equals("POST")) {
                return "toggleLike";
            }
        }
        
        if (pathInfo == null || pathInfo.equals("/")) {
            logger.debug("pathInfo符合条件，继续处理相对路径");
            // 根据相对路径决定默认方法
            if (relativeURI.equals("/api/property-fees")) {
                return requestMethod.equals("GET") ? "getUnpaidProperties" : null;
            } else if (relativeURI.equals("/api/carparks")) {
                if (requestMethod.equals("GET")) {
                    return "getAllCarParks";
                } else if (requestMethod.equals("POST")) {
                    return "createCarPark";
                }
                return null;
            } else if (relativeURI.equals("/api/visitors")) {
                if (requestMethod.equals("GET")) {
                    return "getAllVisitors";
                } else if (requestMethod.equals("POST")) {
                    return "createVisitor";
                }
                return null;
            } else if (relativeURI.equals("/api/moments")) {
                if (requestMethod.equals("GET")) {
                    return "getMoments";
                } else if (requestMethod.equals("POST")) {
                    return "createMoment";
                }
                return null;
            } else if (relativeURI.equals("/api/second-hand")) {
                if (requestMethod.equals("GET")) {
                    return "getItemsByCondition";
                } else if (requestMethod.equals("POST")) {
                    return "publishItem";
                }
                return null;
            } else if (relativeURI.equals("/api/activities")) {
                logger.debug("匹配到/api/activities，requestMethod为{}", requestMethod);
                if (requestMethod.equals("GET")) {
                    return "getActivities";
                } else if (requestMethod.equals("POST")) {
                    return "publishActivity";
                }
                return null;
            } else if (relativeURI.equals("/api/lost-found")) {
                logger.debug("匹配到/api/lost-found，requestMethod为{}", requestMethod);
                if (requestMethod.equals("GET")) {
                    return "getLostFounds";
                } else if (requestMethod.equals("POST")) {
                    return "publishLostFound";
                }
                return null;
            } else if (relativeURI.equals("/api/repairs")) {
                logger.debug("匹配到/api/repairs，requestMethod为{}", requestMethod);
                if (requestMethod.equals("GET")) {
                    return "getRepairsByUserId";
                } else if (requestMethod.equals("POST")) {
                    return "createRepair";
                }
                return null;
            } else if (relativeURI.equals("/api/repairs/all")) {
                logger.debug("匹配到/api/repairs/all，requestMethod为{}", requestMethod);
                if (requestMethod.equals("GET")) {
                    return "getAllRepairs";
                }
                return null;
            } else if (relativeURI.equals("/api/repairs/assigned")) {
                logger.debug("匹配到/api/repairs/assigned，requestMethod为{}", requestMethod);
                if (requestMethod.equals("GET")) {
                    return "getRepairsByAssignedTo";
                }
                return null;
            } else if (relativeURI.equals("/api/recommendations")) {
                return requestMethod.equals("GET") ? "getRecommendations" : null;
            } else if (relativeURI.equals("/api/weather")) {
                return requestMethod.equals("GET") ? "getCurrentWeather" : null;
            } else {
                logger.debug("未匹配到任何根路径处理方法，relativeURI: {}", relativeURI);
            }
        } else {
            logger.debug("pathInfo不符合根路径条件: '{}'", pathInfo);
        }

        // 处理其他路径请求 - 只有当pathInfo不为null时才处理
        if (pathInfo != null) {
            // 特殊处理/api/repairs/all和/api/repairs/assigned路径
            if (relativeURI.equals("/api/repairs/all")) {
                logger.debug("匹配到/api/repairs/all，requestMethod为{}", requestMethod);
                if (requestMethod.equals("GET")) {
                    return "getAllRepairs";
                }
                return null;
            } else if (relativeURI.equals("/api/repairs/assigned")) {
                logger.debug("匹配到/api/repairs/assigned，requestMethod为{}", requestMethod);
                if (requestMethod.equals("GET")) {
                    return "getRepairsByAssignedTo";
                }
                return null;
            }
            
            // 特殊处理/api/activities路径
            logger.debug("检查activities路径: relativeURI={}, startsWith=/api/activities/={}", relativeURI, relativeURI.startsWith("/api/activities/"));
            if (relativeURI.startsWith("/api/activities/")) {
                String[] pathSegments = pathInfo.split("/");
                logger.debug("处理activities路径: pathInfo={}, pathSegments.length={}, relativeURI={}", pathInfo, pathSegments.length, relativeURI);
                for (int i = 0; i < pathSegments.length; i++) {
                    logger.debug("pathSegments[{}]={}", i, pathSegments[i]);
                }
                if (pathSegments.length >= 4) {
                    String activityIdSegment = pathSegments[3];
                    logger.debug("activityIdSegment={}, isNumeric={}", activityIdSegment, isNumeric(activityIdSegment));
                    if (isNumeric(activityIdSegment)) {
                        switch (requestMethod) {
                            case "GET":
                                if (pathSegments.length == 4) {
                                    return "getActivityById";
                                } else if (pathSegments.length == 5 && pathSegments[4].equals("checkin-log")) {
                                    return "getActivityCheckinLog";
                                }
                                break;
                            case "PUT":
                                if (pathSegments.length == 4) {
                                    return "updateActivity";
                                }
                                break;
                            case "DELETE":
                                if (pathSegments.length == 4) {
                                    return "deleteActivity";
                                }
                                break;
                            case "POST":
                                logger.debug("POST请求: pathSegments.length={}, pathSegments[3]={}", pathSegments.length, pathSegments[3]);
                                if (pathSegments.length == 4 && pathSegments[3].equals("sign")) {
                                    return "signUpActivity";
                                } else if (pathSegments.length == 5 && pathSegments[4].equals("sign-check")) {
                                    return "signCheck";
                                } else if (pathSegments.length == 4 && pathSegments[3].equals("unsign")) {
                                    return "cancelSignUp";
                                }
                                break;
                        }
                    }
                }
            }
            
            String[] pathSegments = pathInfo.split("/");
            if (pathSegments.length < 2) {
                return null;
            }

            // 第一个路径段决定方法名
            String methodSegment = pathSegments[1];
            // 处理用户相关API（同时支持单数和复数形式）
            if (relativeURI.startsWith("/api/user") || relativeURI.startsWith("/api/users")) {
                switch (requestMethod) {
                    case "POST":
                        if (methodSegment.equals("register")) {
                            return "register";
                        } else if (methodSegment.equals("login")) {
                            return "login";
                        } else if (methodSegment.equals("refreshToken")) {
                            return "refreshToken";
                        } else if (isNumeric(methodSegment)) {
                            if (pathSegments.length == 3) {
                                if (pathSegments[2].equals("auth")) {
                                    return "applyRealNameAuth";
                                } else if (pathSegments[2].equals("password")) {
                                    return "changePassword";
                                } else if (pathSegments[2].equals("reset")) {
                                    return "resetPassword";
                                }
                            }
                        }
                        break;
                    case "GET":
                        if (methodSegment.equals("checkUsername")) {
                            return "checkUsername";
                        } else if (methodSegment.equals("checkPhone")) {
                            return "checkPhone";
                        } else if (methodSegment.equals("residents")) {
                            if (pathSegments.length == 3 && pathSegments[2].equals("room")) {
                                return "getResidentByRoom";
                            }
                            return "getAllResidents";
                        } else if (methodSegment.equals("properties")) {
                            return "getAllPropertyAdmins";
                        } else if (methodSegment.equals("me")) {
                            // 获取当前登录用户信息
                            return "getCurrentUser";
                        } else if (isNumeric(methodSegment)) {
                            // 获取单个用户信息
                            return "getUser";
                        }
                        break;
                    case "PUT":
                        if (isNumeric(methodSegment)) {
                            if (pathSegments.length == 3 && pathSegments[2].equals("password")) {
                                return "updatePassword";
                            }
                            return "updateUser";
                        }
                        break;
                    case "DELETE":
                        if (isNumeric(methodSegment)) {
                            return "deleteUser";
                        }
                        break;
                }
            } else if (relativeURI.startsWith("/api/property-fees")) {
                switch (requestMethod) {
                    case "GET":
                        if (isNumeric(methodSegment)) {
                            return "getPropertyFeeById";
                        } else if (methodSegment.equals("records")) {
                            return "getPropertyRecords";
                        } else if (methodSegment.equals("pending")) {
                            return "getPendingProperty";
                        }
                        break;
                    case "POST":
                        if (methodSegment.equals("pay")) {
                            return "payPropertyFee";
                        } else if (methodSegment.equals("records")) {
                            return "getPropertyRecords";
                        }
                        return "addPropertyFee";
                    case "PUT":
                        if (isNumeric(methodSegment)) {
                            return "updatePropertyFee";
                        }
                        break;
                    case "DELETE":
                        if (isNumeric(methodSegment)) {
                            return "deletePropertyFee";
                        }
                        break;
                }
            } else if (relativeURI.startsWith("/api/carparks")) {
                switch (requestMethod) {
                    case "GET":
                        if (isNumeric(methodSegment)) {
                            return "getCarParkById";
                        }
                        break;
                    case "POST":
                        return "createCarPark";
                    case "PUT":
                        if (isNumeric(methodSegment)) {
                            return "updateCarPark";
                        }
                        break;
                    case "DELETE":
                        if (isNumeric(methodSegment)) {
                            return "deleteCarPark";
                        }
                        break;
                }
            } else if (relativeURI.startsWith("/api/visitors")) {
                switch (requestMethod) {
                    case "GET":
                        if (isNumeric(methodSegment)) {
                            return "getVisitorById";
                        }
                        break;
                    case "POST":
                        return "addVisitor";
                    case "PUT":
                        if (isNumeric(methodSegment)) {
                            return "updateVisitor";
                        }
                        break;
                    case "DELETE":
                        if (isNumeric(methodSegment)) {
                            return "deleteVisitor";
                        }
                        break;
                }
            } else if (relativeURI.startsWith("/api/moments")) {
                switch (requestMethod) {
                    case "GET":
                        if (isNumeric(methodSegment)) {
                            if (pathSegments.length == 4 && pathSegments[3].equals("comments")) {
                                return "getMomentComments";
                            }
                            return "getMomentById";
                        }
                        break;
                    case "POST":
                        if (pathSegments.length == 3) {
                            // 根路径POST请求，用于创建新动态
                            return "createMoment";
                        } else if (pathSegments.length == 4 && isNumeric(methodSegment) && pathSegments[3].equals("like")) {
                            return "likeMoment";
                        } else if (pathSegments.length == 4 && isNumeric(methodSegment) && pathSegments[3].equals("unlike")) {
                            return "unlikeMoment";
                        } else if (pathSegments.length == 4 && pathSegments[3].equals("comment")) {
                            return "addMomentComment";
                        }
                        break;
                    case "PUT":
                        if (isNumeric(methodSegment)) {
                            return "updateMoment";
                        }
                        break;
                    case "DELETE":
                        if (isNumeric(methodSegment)) {
                            return "deleteMoment";
                        }
                        break;
                }
            } else if (relativeURI.startsWith("/api/second-hand")) {
                switch (requestMethod) {
                    case "GET":
                        if (isNumeric(methodSegment)) {
                            return "getItemById";
                        }
                        break;
                    case "PUT":
                        if (isNumeric(methodSegment)) {
                            return "updateItem";
                        }
                        break;
                    case "DELETE":
                        if (isNumeric(methodSegment)) {
                            return "deleteItem";
                        }
                        break;
                }
            } else if (relativeURI.startsWith("/api/activities")) {
                switch (requestMethod) {
                    case "GET":
                        if (isNumeric(methodSegment)) {
                            return "getActivityById";
                        }
                        break;
                    case "PUT":
                        if (isNumeric(methodSegment)) {
                            return "updateActivity";
                        }
                        break;
                    case "DELETE":
                        if (isNumeric(methodSegment)) {
                            return "deleteActivity";
                        }
                        break;
                    case "POST":
                        if (pathSegments.length >= 3 && isNumeric(methodSegment) && pathSegments[2].equals("sign")) {
                            return "signUpActivity";
                        } else if (pathSegments.length >= 3 && isNumeric(methodSegment) && pathSegments[2].equals("sign-check")) {
                            return "signCheck";
                        } else if (pathSegments.length >= 3 && isNumeric(methodSegment) && pathSegments[2].equals("unsign")) {
                            return "cancelSignUp";
                        }
                        break;
                }
            } else if (relativeURI.startsWith("/api/lost-found")) {
                switch (requestMethod) {
                    case "GET":
                        if (isNumeric(methodSegment)) {
                            return "getLostFoundById";
                        }
                        break;
                    case "PUT":
                        if (isNumeric(methodSegment)) {
                            return "updateLostFound";
                        }
                        break;
                    case "DELETE":
                        if (isNumeric(methodSegment)) {
                            return "deleteLostFound";
                        }
                        break;
                }
            } else if (relativeURI.startsWith("/api/repairs")) {
                switch (requestMethod) {
                    case "GET":
                        if (isNumeric(methodSegment)) {
                            return "getRepairById";
                        } else if (methodSegment.equals("assigned")) {
                            return "getRepairsByAssignedTo";
                        }
                        break;
                    case "PUT":
                        if (isNumeric(methodSegment)) {
                            if (pathSegments.length == 3 && pathSegments[2].equals("status")) {
                                return "updateRepairStatus";
                            } else if (pathSegments.length == 3 && pathSegments[2].equals("assign")) {
                                return "assignRepairman";
                            }
                            return "updateRepair";
                        }
                        break;
                    case "DELETE":
                        if (isNumeric(methodSegment)) {
                            return "deleteRepair";
                        }
                        break;
                }
            }
            return null;
        }
        return null;
    }
}