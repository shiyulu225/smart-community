package com.smartcommunity.filter;

import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.*;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * 缓存请求体的HttpServletRequest包装器
 * 允许多次读取请求体内容
 */
public class CachedRequestBodyHttpServletRequest extends HttpServletRequestWrapper {
    private byte[] requestBody;
    private String charset;
    private Map<String, Object> attributes = new HashMap<>();

    public CachedRequestBodyHttpServletRequest(HttpServletRequest request) throws IOException {
        super(request);
        // 保存字符编码
        this.charset = request.getCharacterEncoding();
        if (this.charset == null) {
            this.charset = "UTF-8";
        }
        // 读取请求体并缓存
        requestBody = readRequestBody(request);
        // 复制原始请求的属性
        copyAttributes(request);
    }
    
    /**
     * 复制原始请求的所有属性到当前请求对象
     * @param request 原始请求对象
     */
    private void copyAttributes(HttpServletRequest request) {
        Enumeration<String> attributeNames = request.getAttributeNames();
        while (attributeNames.hasMoreElements()) {
            String attributeName = attributeNames.nextElement();
            Object attributeValue = request.getAttribute(attributeName);
            setAttribute(attributeName, attributeValue);
        }
    }

    @Override
    public Object getAttribute(String name) {
        // 先从本地属性映射获取
        Object value = attributes.get(name);
        if (value != null) {
            return value;
        }
        // 如果本地没有，再从原始请求获取
        return super.getAttribute(name);
    }

    @Override
    public void setAttribute(String name, Object value) {
        // 将属性保存到本地映射
        attributes.put(name, value);
        // 同时也保存到原始请求，确保兼容性
        super.setAttribute(name, value);
    }

    @Override
    public void removeAttribute(String name) {
        // 从本地映射移除
        attributes.remove(name);
        // 同时也从原始请求移除
        super.removeAttribute(name);
    }

    @Override
    public Enumeration<String> getAttributeNames() {
        // 合并本地属性和原始请求的属性名
        Map<String, Object> allAttributes = new HashMap<>(attributes);
        Enumeration<String> originalNames = super.getAttributeNames();
        while (originalNames.hasMoreElements()) {
            String name = originalNames.nextElement();
            if (!allAttributes.containsKey(name)) {
                allAttributes.put(name, super.getAttribute(name));
            }
        }
        return java.util.Collections.enumeration(allAttributes.keySet());
    }

    private byte[] readRequestBody(HttpServletRequest request) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (InputStream inputStream = request.getInputStream()) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
        }
        return baos.toByteArray();
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
        final ByteArrayInputStream bais = new ByteArrayInputStream(requestBody);
        return new ServletInputStream() {
            @Override
            public boolean isFinished() {
                return bais.available() == 0;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(javax.servlet.ReadListener readListener) {
                // 不支持异步读取
            }

            @Override
            public int read() throws IOException {
                return bais.read();
            }
        };
    }

    @Override
    public BufferedReader getReader() throws IOException {
        return new BufferedReader(new InputStreamReader(getInputStream()));
    }

    /**
     * 获取请求体内容字符串
     */
    public String getRequestBodyAsString() throws IOException {
        if (requestBody == null || requestBody.length == 0) {
            return "";
        }
        String charset = getCharacterEncoding();
        if (charset == null) {
            charset = "UTF-8";
        }
        return new String(requestBody, charset);
    }
}