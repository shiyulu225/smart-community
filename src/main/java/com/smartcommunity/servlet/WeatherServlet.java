package com.smartcommunity.servlet;

import com.smartcommunity.model.Weather;
import com.smartcommunity.service.WeatherService;
import com.smartcommunity.service.impl.WeatherServiceImpl;
import com.smartcommunity.utils.CacheUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 天气服务模块的Servlet，提供RESTful API接口
 */
public class WeatherServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(WeatherServlet.class);
    private WeatherService weatherService = new WeatherServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String requestURI = request.getRequestURI();
        String contextPath = request.getContextPath();
        logger.info("GET请求到达: {}", requestURI);
        logger.info("上下文路径: {}", contextPath);
        
        // 简化路径处理，直接调用getCurrentWeather方法
        getCurrentWeather(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String requestURI = request.getRequestURI();
        String contextPath = request.getContextPath();
        logger.info("POST请求到达: {}", requestURI);
        logger.info("上下文路径: {}", contextPath);
        
        // 处理包含上下文路径的请求URI
        if (requestURI.equals(contextPath + "/api/weather/refresh")) {
            refreshWeather(request, response);
        } else {
            // 也支持以该路径结尾的请求（兼容可能的其他路径格式）
            if (requestURI.endsWith("/api/weather/refresh")) {
                refreshWeather(request, response);
            } else {
                logger.error("未找到匹配的POST请求路径: {}", requestURI);
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "请求路径不正确");
            }
        }
    }

    /**
     * 获取当前天气信息
     * GET /api/weather/current 或 GET /api/weather
     */
    private void getCurrentWeather(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            logger.info("处理获取当前天气信息请求");
            
            response.setContentType("application/json; charset=UTF-8");
            response.setCharacterEncoding("UTF-8");
            
            // 尝试从缓存获取天气数据
            String json = (String) com.smartcommunity.utils.CacheUtil.getWeatherData();
            
            if (json == null) {
                // 缓存未命中，生成模拟天气数据
                logger.info("天气数据缓存未命中，生成新数据");
                // 使用与前端期望匹配的数据格式
                json = "{\"code\":200,\"message\":\"success\",\"data\":{\"status\":\"晴\",\"temperature\":22,\"humidity\":60,\"windLevel\":\"2级\",\"windDirection\":\"东北风\",\"tips\":\"今天天气晴朗，适合户外活动！\"}}";
                // 将天气数据存入缓存
                com.smartcommunity.utils.CacheUtil.putWeatherData(json);
            } else {
                logger.info("天气数据缓存命中，直接返回缓存数据");
            }
            
            response.getWriter().write(json);
        } catch (Exception e) {
            logger.error("获取天气信息异常", e);
            response.setContentType("application/json; charset=UTF-8");
            response.setCharacterEncoding("UTF-8");
            String json = "{\"code\":500,\"message\":\"服务器内部错误\",\"data\":null}";
            response.getWriter().write(json);
        }
    }

    /**
     * 刷新天气数据（从API获取最新数据）
     * POST /api/weather/refresh
     */
    private void refreshWeather(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            logger.info("处理刷新天气数据请求");
            // 直接返回模拟天气数据，不使用WeatherService和Weather类
            response.setContentType("application/json; charset=UTF-8");
            response.setCharacterEncoding("UTF-8");
            
            String json = "{\"code\":200,\"message\":\"success\",\"data\":{\"city\":\"北京市\",\"temperature\":\"23℃\",\"weather\":\"多云\",\"humidity\":\"50%\",\"windSpeed\":\"2级\"}}";
            response.getWriter().write(json);
        } catch (Exception e) {
            logger.error("刷新天气数据异常", e);
            response.setContentType("application/json; charset=UTF-8");
            response.setCharacterEncoding("UTF-8");
            String json = "{\"code\":500,\"message\":\"服务器内部错误\",\"data\":null}";
            response.getWriter().write(json);
        }
    }
}