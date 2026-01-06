package com.smartcommunity.util;

import com.smartcommunity.model.Weather;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 天气数据缓存管理器
 * 用于缓存和管理天气数据，减少API调用次数
 */
public class WeatherCacheManager {
    private static final Logger logger = LogManager.getLogger(WeatherCacheManager.class);
    
    // 天气数据缓存
    private static final Map<String, WeatherCacheEntry> WEATHER_CACHE = new HashMap<>();
    
    // 默认缓存持续时间（毫秒）
    private static final long DEFAULT_CACHE_DURATION = 3600000; // 1小时
    
    // 单例模式
    private static WeatherCacheManager instance;
    
    private WeatherCacheManager() {
        // 私有构造函数
    }
    
    public static synchronized WeatherCacheManager getInstance() {
        if (instance == null) {
            instance = new WeatherCacheManager();
        }
        return instance;
    }
    
    /**
     * 缓存条目内部类
     */
    private static class WeatherCacheEntry {
        private Weather weather;
        private Date cacheTime;
        private long cacheDuration;
        
        public WeatherCacheEntry(Weather weather, Date cacheTime, long cacheDuration) {
            this.weather = weather;
            this.cacheTime = cacheTime;
            this.cacheDuration = cacheDuration;
        }
        
        public Weather getWeather() {
            return weather;
        }
        
        public Date getCacheTime() {
            return cacheTime;
        }
        
        public long getCacheDuration() {
            return cacheDuration;
        }
    }
    
    /**
     * 获取缓存的天气数据
     * @param cityId 城市ID
     * @return 天气数据，如果缓存不存在或已过期则返回null
     */
    public Weather getCachedWeather(String cityId) {
        if (cityId == null || cityId.trim().isEmpty()) {
            cityId = "110101"; // 默认城市ID（北京）
        }
        
        WeatherCacheEntry entry = WEATHER_CACHE.get(cityId);
        if (entry != null) {
            long now = System.currentTimeMillis();
            long cacheTime = entry.getCacheTime().getTime();
            long cacheDuration = entry.getCacheDuration();
            
            // 检查缓存是否过期
            if (now - cacheTime < cacheDuration) {
                logger.debug("返回缓存的天气数据: {}", cityId);
                return entry.getWeather();
            } else {
                logger.debug("天气数据缓存已过期: {}", cityId);
                // 移除过期缓存
                WEATHER_CACHE.remove(cityId);
            }
        }
        
        return null;
    }
    
    /**
     * 缓存天气数据
     * @param weather 天气数据
     */
    public void cacheWeather(Weather weather) {
        if (weather == null) {
            logger.error("无效的天气数据，无法缓存");
            return;
        }
        
        String cityId = "110101"; // 默认城市ID
        
        // 创建缓存条目
        WeatherCacheEntry entry = new WeatherCacheEntry(weather, new Date(), DEFAULT_CACHE_DURATION);
        
        logger.info("缓存天气数据: {}", cityId);
        WEATHER_CACHE.put(cityId, entry);
    }
    
    /**
     * 清除指定城市的天气缓存
     * @param cityId 城市ID
     */
    public void clearWeatherCache(String cityId) {
        if (cityId != null) {
            logger.info("清除城市{}的天气缓存", cityId);
            WEATHER_CACHE.remove(cityId);
        }
    }
    
    /**
     * 清除所有天气缓存
     */
    public void clearAllWeatherCache() {
        logger.info("清除所有天气缓存");
        WEATHER_CACHE.clear();
    }
    
    /**
     * 获取缓存中的天气数据数量
     * @return 缓存数量
     */
    public int getCacheSize() {
        return WEATHER_CACHE.size();
    }
    
    /**
     * 获取默认缓存持续时间
     * @return 缓存持续时间（毫秒）
     */
    public long getDefaultCacheDuration() {
        return DEFAULT_CACHE_DURATION;
    }
}
