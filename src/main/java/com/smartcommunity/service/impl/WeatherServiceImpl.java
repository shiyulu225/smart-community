package com.smartcommunity.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcommunity.model.Weather;
import com.smartcommunity.service.WeatherService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Date;

/**
 * 天气服务实现类
 */
public class WeatherServiceImpl implements WeatherService {
    private static final Logger logger = LogManager.getLogger(WeatherServiceImpl.class);
    
    // 天气API请求URL（当前未使用，保留供未来扩展）
    private static final String WEATHER_URL = "https://restapi.amap.com/v3/weather/weatherInfo?city=%s&key=%s";
    
    // 缓存的天气数据
    private Weather cachedWeather;
    // 上次更新时间
    private Date lastUpdateTime;
    // 缓存有效期（30分钟）
    private static final long CACHE_EXPIRE_TIME = 30 * 60 * 1000;
    
    private ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public Weather getCurrentWeather() {
        logger.info("使用模拟天气数据");
        return createMockWeather();
    }
    
    @Override
    public Weather refreshWeather() {
        logger.info("刷新模拟天气数据");
        return createMockWeather();
    }
    

    
    /**
     * 生成天气温馨提示
     */
    private String generateWeatherTips(Weather weather) {
        String status = weather.getStatus();
        Integer temperature = weather.getTemperature();
        
        if (status.contains("雨")) {
            return "今天有雨，出门请带伞！";
        } else if (status.contains("雪")) {
            return "今天有雪，注意防滑保暖！";
        } else if (status.contains("晴")) {
            if (temperature > 30) {
                return "今天天气晴朗，气温较高，请注意防晒和补水！";
            } else if (temperature < 10) {
                return "今天天气晴朗，但气温较低，请注意保暖！";
            } else {
                return "今天天气晴朗，适合户外活动！";
            }
        } else if (status.contains("雾")) {
            return "今天有雾，能见度较低，请注意交通安全！";
        } else if (status.contains("阴")) {
            return "今天天气阴沉，请注意调整心情！";
        } else {
            return "今天天气一般，祝您生活愉快！";
        }
    }
    
    /**
     * 创建模拟天气数据（当API调用失败时使用）
     */
    private Weather createMockWeather() {
        Weather weather = new Weather();
        weather.setStatus("晴");
        weather.setTemperature(22);
        weather.setFeelsLikeTemperature(24);
        weather.setHumidity(60);
        weather.setWindLevel("2级");
        weather.setWindDirection("东北风");
        weather.setVisibility(10.0);
        weather.setAqi(45);
        weather.setUpdateTime(new Date());
        weather.setTips("今天天气晴朗，适合户外活动！");
        
        // 缓存模拟数据
        cachedWeather = weather;
        lastUpdateTime = new Date();
        
        logger.info("使用模拟天气数据");
        return weather;
    }
}
