package com.smartcommunity.service;

import com.smartcommunity.model.Weather;

/**
 * 天气服务接口
 */
public interface WeatherService {
    
    /**
     * 获取当前社区所在地的天气信息
     * @return 天气信息对象
     */
    Weather getCurrentWeather();
    
    /**
     * 刷新天气数据（从API获取最新数据并缓存）
     * @return 刷新后的天气信息对象
     */
    Weather refreshWeather();
}
