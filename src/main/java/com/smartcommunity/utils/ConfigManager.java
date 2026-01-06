package com.smartcommunity.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigManager {
    private static Properties dbProps = new Properties();
    private static Properties jwtProps = new Properties();
    private static Properties appProps = new Properties();

    // 静态初始化块，加载配置文件
    static {
        try {
            // 加载数据库配置
            InputStream dbStream = ConfigManager.class.getClassLoader().getResourceAsStream("config/db.properties");
            if (dbStream != null) {
                dbProps.load(dbStream);
                dbStream.close();
            }

            // 加载JWT配置
            InputStream jwtStream = ConfigManager.class.getClassLoader().getResourceAsStream("config/jwt.properties");
            if (jwtStream != null) {
                jwtProps.load(jwtStream);
                jwtStream.close();
            }

            // 加载应用配置
            InputStream appStream = ConfigManager.class.getClassLoader().getResourceAsStream("config/app.properties");
            if (appStream != null) {
                appProps.load(appStream);
                appStream.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("加载配置文件失败: " + e.getMessage());
        }
    }

    // 获取数据库配置
    public static String getDbProperty(String key) {
        return dbProps.getProperty(key);
    }
    
    // 获取数据库配置（带默认值）
    public static String getDbProperty(String key, String defaultValue) {
        return dbProps.getProperty(key, defaultValue);
    }

    // 获取JWT配置
    public static String getJwtProperty(String key) {
        return jwtProps.getProperty(key);
    }
    
    // 获取JWT配置（带默认值）
    public static String getJwtProperty(String key, String defaultValue) {
        return jwtProps.getProperty(key, defaultValue);
    }

    // 获取应用配置
    public static String getAppProperty(String key) {
        return appProps.getProperty(key);
    }

    // 获取应用配置（带默认值）
    public static String getAppProperty(String key, String defaultValue) {
        return appProps.getProperty(key, defaultValue);
    }

    // 获取JWT过期时间
    public static long getJwtExpiration() {
        String expiration = getJwtProperty("jwt.expiration");
        return expiration != null ? Long.parseLong(expiration) : 86400000;
    }

    // 获取JWT刷新令牌过期时间
    public static long getJwtRefreshExpiration() {
        String expiration = getJwtProperty("jwt.refreshExpiration");
        return expiration != null ? Long.parseLong(expiration) : 604800000;
    }

    // 获取数据库连接池最大连接数
    public static int getDbMaxTotal() {
        String maxTotal = getDbProperty("jdbc.maxTotal");
        return maxTotal != null ? Integer.parseInt(maxTotal) : 20;
    }

    // 获取数据库连接池初始连接数
    public static int getDbInitialSize() {
        String initialSize = getDbProperty("jdbc.initialSize");
        return initialSize != null ? Integer.parseInt(initialSize) : 5;
    }
}