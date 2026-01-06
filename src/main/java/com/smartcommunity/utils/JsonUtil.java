package com.smartcommunity.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * JSON工具类
 */
public class JsonUtil {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 解析请求体为Map
     * @param request HttpServletRequest
     * @return 解析后的Map
     * @throws IOException IOException
     */
    public static Map<String, Object> parseRequest(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        String requestBody = sb.toString();
        // 处理空请求体情况
        if (requestBody == null || requestBody.trim().isEmpty()) {
            return new HashMap<>();
        }
        return objectMapper.readValue(requestBody, Map.class);
    }

    /**
     * 将对象转换为JSON字符串
     * @param object 对象
     * @return JSON字符串
     * @throws IOException IOException
     */
    public static String toJson(Object object) throws IOException {
        return objectMapper.writeValueAsString(object);
    }

    /**
     * 将JSON字符串转换为对象
     * @param json JSON字符串
     * @param clazz 目标类
     * @param <T> 泛型
     * @return 转换后的对象
     * @throws IOException IOException
     */
    public static <T> T fromJson(String json, Class<T> clazz) throws IOException {
        return objectMapper.readValue(json, clazz);
    }
}