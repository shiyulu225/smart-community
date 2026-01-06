package com.smartcommunity.filter;

import javax.servlet.*;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;
import java.io.IOException;

public class StaticContentEncodingFilter implements Filter {
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 初始化方法
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        // 使用响应包装器来拦截Content-Type设置
        HttpServletResponse wrappedResponse = new HttpServletResponseWrapper((HttpServletResponse) response) {
            @Override
            public void setContentType(String contentType) {
                if (contentType != null) {
                    if ((contentType.startsWith("text/") || contentType.endsWith("/html") || 
                         contentType.endsWith("/xml") || contentType.endsWith("/json")) &&
                        !contentType.contains("charset=")) {
                        super.setContentType(contentType + "; charset=UTF-8");
                        return;
                    }
                }
                super.setContentType(contentType);
            }
        };
        
        chain.doFilter(request, wrappedResponse);
    }

    @Override
    public void destroy() {
        // 销毁方法
    }
}