package com.smartcommunity.model;

import java.util.Date;

/**
 * 天气信息模型
 */
public class Weather {
    // 天气状态（晴、多云、阴、小雨、中雨、大雨等）
    private String status;
    // 温度，单位：℃
    private Integer temperature;
    // 体感温度，单位：℃
    private Integer feelsLikeTemperature;
    // 湿度，单位：%
    private Integer humidity;
    // 风力等级
    private String windLevel;
    // 风向
    private String windDirection;
    // 能见度，单位：km
    private Double visibility;
    // 空气质量指数
    private Integer aqi;
    // 更新时间
    private Date updateTime;
    // 温馨提示
    private String tips;
    
    // Getter和Setter方法
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Integer getTemperature() {
        return temperature;
    }
    
    public void setTemperature(Integer temperature) {
        this.temperature = temperature;
    }
    
    public Integer getFeelsLikeTemperature() {
        return feelsLikeTemperature;
    }
    
    public void setFeelsLikeTemperature(Integer feelsLikeTemperature) {
        this.feelsLikeTemperature = feelsLikeTemperature;
    }
    
    public Integer getHumidity() {
        return humidity;
    }
    
    public void setHumidity(Integer humidity) {
        this.humidity = humidity;
    }
    
    public String getWindLevel() {
        return windLevel;
    }
    
    public void setWindLevel(String windLevel) {
        this.windLevel = windLevel;
    }
    
    public String getWindDirection() {
        return windDirection;
    }
    
    public void setWindDirection(String windDirection) {
        this.windDirection = windDirection;
    }
    
    public Double getVisibility() {
        return visibility;
    }
    
    public void setVisibility(Double visibility) {
        this.visibility = visibility;
    }
    
    public Integer getAqi() {
        return aqi;
    }
    
    public void setAqi(Integer aqi) {
        this.aqi = aqi;
    }
    
    public Date getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
    
    public String getTips() {
        return tips;
    }
    
    public void setTips(String tips) {
        this.tips = tips;
    }
    
    @Override
    public String toString() {
        return "Weather{" +
                "status='" + status + '\'' +
                ", temperature=" + temperature +
                ", feelsLikeTemperature=" + feelsLikeTemperature +
                ", humidity=" + humidity +
                ", windLevel='" + windLevel + '\'' +
                ", windDirection='" + windDirection + '\'' +
                ", visibility=" + visibility +
                ", aqi=" + aqi +
                ", updateTime=" + updateTime +
                ", tips='" + tips + '\'' +
                '}';
    }
}
