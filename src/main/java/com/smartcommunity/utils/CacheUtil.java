package com.smartcommunity.utils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * 缓存工具类，用于缓存热点数据
 */
public class CacheUtil {
    // 缓存容器
    private static final Map<String, CacheItem> CACHE_MAP = new ConcurrentHashMap<>();
    
    // 默认缓存过期时间（毫秒）
    private static final long DEFAULT_EXPIRE_TIME = 5 * 60 * 1000; // 5分钟
    
    // 天气数据缓存过期时间（毫秒）
    private static final long WEATHER_EXPIRE_TIME = 30 * 60 * 1000; // 30分钟
    
    // 活动列表缓存过期时间（毫秒）
    private static final long ACTIVITY_LIST_EXPIRE_TIME = 10 * 60 * 1000; // 10分钟
    
    /**
     * 缓存项类
     */
    private static class CacheItem {
        private Object data;
        private long expireTime;
        
        public CacheItem(Object data, long expireTime) {
            this.data = data;
            this.expireTime = expireTime;
        }
        
        public Object getData() {
            return data;
        }
        
        public long getExpireTime() {
            return expireTime;
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() > expireTime;
        }
    }
    
    /**
     * 存入缓存
     * @param key 缓存键
     * @param data 缓存数据
     * @param expireTime 过期时间（毫秒）
     */
    public static void put(String key, Object data, long expireTime) {
        if (key == null || data == null) {
            return;
        }
        CACHE_MAP.put(key, new CacheItem(data, System.currentTimeMillis() + expireTime));
    }
    
    /**
     * 存入缓存，使用默认过期时间
     * @param key 缓存键
     * @param data 缓存数据
     */
    public static void put(String key, Object data) {
        put(key, data, DEFAULT_EXPIRE_TIME);
    }
    
    /**
     * 存入天气数据缓存
     * @param data 天气数据
     */
    public static void putWeatherData(Object data) {
        put("weather_current", data, WEATHER_EXPIRE_TIME);
    }
    
    /**
     * 存入活动列表缓存
     * @param status 活动状态
     * @param limit 限制数
     * @param offset 偏移量
     * @param data 活动列表数据
     */
    public static void putActivityList(Integer status, Integer limit, Integer offset, Object data) {
        String key = generateActivityListKey(status, limit, offset);
        put(key, data, ACTIVITY_LIST_EXPIRE_TIME);
    }
    
    /**
     * 获取缓存
     * @param key 缓存键
     * @return 缓存数据，如果不存在或已过期则返回null
     */
    public static Object get(String key) {
        if (key == null) {
            return null;
        }
        
        CacheItem cacheItem = CACHE_MAP.get(key);
        if (cacheItem == null || cacheItem.isExpired()) {
            if (cacheItem != null) {
                // 缓存已过期，移除
                CACHE_MAP.remove(key);
            }
            return null;
        }
        
        return cacheItem.getData();
    }

    /**
     * 获取缓存，如果不存在则通过Supplier获取数据并缓存
     * @param key 缓存键
     * @param supplier 数据提供者
     * @return 缓存数据
     */
    public static Object get(String key, Supplier supplier) {
        if (key == null || supplier == null) {
            return null;
        }
        
        // 先尝试从缓存获取
        Object cachedData = get(key);
        if (cachedData != null) {
            return cachedData;
        }
        
        // 缓存不存在，通过Supplier获取数据
        Object newData = supplier.get();
        if (newData != null) {
            put(key, newData);
        }
        
        return newData;
    }

    /**
     * 获取天气数据缓存
     * @return 天气数据
     */
    public static Object getWeatherData() {
        return get("weather_current");
    }
    
    /**
     * 获取活动列表缓存
     * @param status 活动状态
     * @param limit 限制数
     * @param offset 偏移量
     * @return 活动列表数据
     */
    public static Object getActivityList(Integer status, Integer limit, Integer offset) {
        String key = generateActivityListKey(status, limit, offset);
        return get(key);
    }
    
    /**
     * 移除缓存
     * @param key 缓存键
     */
    public static void remove(String key) {
        if (key != null) {
            CACHE_MAP.remove(key);
        }
    }
    
    /**
     * 移除天气数据缓存
     */
    public static void removeWeatherData() {
        remove("weather_current");
    }
    
    /**
     * 清空所有缓存
     */
    public static void clear() {
        CACHE_MAP.clear();
    }
    
    /**
     * 生成活动列表缓存键
     * @param status 活动状态
     * @param limit 限制数
     * @param offset 偏移量
     * @return 缓存键
     */
    private static String generateActivityListKey(Integer status, Integer limit, Integer offset) {
        StringBuilder keyBuilder = new StringBuilder("activity_list_");
        keyBuilder.append(status == null ? "all" : status);
        keyBuilder.append("_");
        keyBuilder.append(limit == null ? 10 : limit);
        keyBuilder.append("_");
        keyBuilder.append(offset == null ? 0 : offset);
        return keyBuilder.toString();
    }
}