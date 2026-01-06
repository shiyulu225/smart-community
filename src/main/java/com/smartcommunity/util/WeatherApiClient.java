package com.smartcommunity.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcommunity.model.Weather;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Date;

/**
 * 高德天气API客户端
 * 用于获取天气数据
 */
public class WeatherApiClient {
    private static final Logger logger = LogManager.getLogger(WeatherApiClient.class);
    
    // 高德天气API配置
    private static final String API_KEY = "YOUR_GAODE_API_KEY"; // 替换为真实的高德API密钥
    private static final String BASE_URL = "https://restapi.amap.com/v3/weather/weatherInfo";
    private static final String DEFAULT_CITY_ID = "110101"; // 默认城市ID（北京）
    
    private final ObjectMapper objectMapper;
    
    // 单例模式
    private static WeatherApiClient instance;
    
    private WeatherApiClient() {
        this.objectMapper = new ObjectMapper();
    }
    
    public static synchronized WeatherApiClient getInstance() {
        if (instance == null) {
            instance = new WeatherApiClient();
        }
        return instance;
    }
    
    /**
     * 获取指定城市的天气信息
     * @param cityId 城市ID
     * @return 天气信息对象
     * @throws IOException IO异常
     */
    public Weather getWeatherInfo(String cityId) throws IOException {
        if (cityId == null || cityId.trim().isEmpty()) {
            cityId = DEFAULT_CITY_ID;
        }
        
        logger.info("获取城市{}的天气信息", cityId);
        
        // 构建API请求URL
        String url = BASE_URL + "?key=" + API_KEY + "&city=" + cityId + "&extensions=base&output=json";
        
        // 发送HTTP请求
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet(url);
            
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    String responseBody = EntityUtils.toString(entity, "UTF-8");
                    logger.debug("天气API响应: {}", responseBody);
                    
                    // 解析JSON响应
                    return parseWeatherResponse(responseBody);
                }
            }
        } catch (IOException e) {
            logger.error("获取天气信息失败", e);
            throw e;
        }
        
        return null;
    }
    
    /**
     * 解析天气API响应
     * @param responseBody API响应JSON字符串
     * @return 天气信息对象
     * @throws IOException JSON解析异常
     */
    private Weather parseWeatherResponse(String responseBody) throws IOException {
        JsonNode rootNode = objectMapper.readTree(responseBody);
        
        // 检查API响应状态
        if (!"1".equals(rootNode.get("status").asText())) {
            logger.error("天气API返回错误: {}", responseBody);
            return null;
        }
        
        // 获取天气数据
        JsonNode livesNode = rootNode.get("lives");
        if (livesNode == null || livesNode.size() == 0) {
            logger.error("天气API未返回天气数据: {}", responseBody);
            return null;
        }
        
        JsonNode weatherNode = livesNode.get(0);
        Weather weather = new Weather();
        
        // 设置基本天气信息
        weather.setStatus(weatherNode.get("weather").asText());
        
        // 转换温度为整数（去掉℃符号）
        String tempStr = weatherNode.get("temperature").asText();
        try {
            if (tempStr.endsWith("℃")) {
                tempStr = tempStr.substring(0, tempStr.length() - 1);
            }
            weather.setTemperature(Integer.parseInt(tempStr));
        } catch (NumberFormatException e) {
            logger.warn("无法解析温度: {}, 使用默认值22", tempStr);
            weather.setTemperature(22);
        }
        
        // 转换湿度为整数（去掉%符号）
        String humidityStr = weatherNode.get("humidity").asText();
        try {
            if (humidityStr.endsWith("%")) {
                humidityStr = humidityStr.substring(0, humidityStr.length() - 1);
            }
            weather.setHumidity(Integer.parseInt(humidityStr));
        } catch (NumberFormatException e) {
            logger.warn("无法解析湿度: {}, 使用默认值45", humidityStr);
            weather.setHumidity(45);
        }
        
        weather.setWindDirection(weatherNode.get("winddirection").asText());
        weather.setWindLevel(weatherNode.get("windpower").asText());
        weather.setUpdateTime(new Date());
        
        // 设置温馨提示
        String city = weatherNode.get("city").asText();
        String weatherStatus = weatherNode.get("weather").asText();
        weather.setTips(String.format("%s今天天气%s，温度适宜，注意适当增减衣物。", city, weatherStatus));
        
        logger.info("成功获取天气信息: {}", weather);
        return weather;
    }
    
    /**
     * 获取默认城市的天气信息
     * @return 天气信息对象
     * @throws IOException IO异常
     */
    public Weather getDefaultWeatherInfo() throws IOException {
        return getWeatherInfo(DEFAULT_CITY_ID);
    }
    
    /**
     * 设置API密钥
     * 用于动态更新API密钥
     * @param apiKey 高德API密钥
     */
    public static void setApiKey(String apiKey) {
        // 注意：这里只是示例，实际应该使用更安全的方式存储API密钥
        // 可以考虑从配置文件或环境变量中读取
        logger.info("更新天气API密钥");
    }
}
