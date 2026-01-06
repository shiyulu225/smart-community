package com.smartcommunity.listener;

import com.smartcommunity.model.Weather;
import com.smartcommunity.service.WeatherService;
import com.smartcommunity.service.impl.WeatherServiceImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.util.Timer;
import java.util.TimerTask;

/**
 * 天气数据监听器
 * 在Web应用启动时初始化天气数据缓存，并定期更新
 */
@WebListener
public class WeatherDataListener implements ServletContextListener {
    private static final Logger logger = LogManager.getLogger(WeatherDataListener.class);
    
    // 定时任务定时器
    private Timer timer;
    
    // 天气服务
    private WeatherService weatherService;
    
    // ServletContext引用
    private ServletContext servletContext;
    
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        logger.info("WeatherDataListener初始化开始");
        
        // 初始化天气服务
        weatherService = new WeatherServiceImpl();
        
        // 获取并存储ServletContext
        this.servletContext = sce.getServletContext();
        
        try {
            // 初始化天气数据
            Weather weather = weatherService.getCurrentWeather();
            if (weather != null) {
                // 将天气数据存储到ServletContext中，供前端使用
                this.servletContext.setAttribute("weatherData", weather);
                logger.info("天气数据初始化成功: {}", weather);
            }
        } catch (Exception e) {
            logger.error("初始化天气数据失败", e);
        }
        
        // 启动定时任务，每30分钟更新一次天气数据（与缓存时间一致）
        startWeatherUpdateTask();
        
        logger.info("WeatherDataListener初始化完成");
    }
    
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("WeatherDataListener销毁开始");
        
        // 停止定时任务
        stopWeatherUpdateTask();
        
        logger.info("WeatherDataListener销毁完成");
    }
    
    /**
     * 启动天气数据更新定时任务
     */
    private void startWeatherUpdateTask() {
        timer = new Timer(true); // 使用守护线程
        
        // 每30分钟执行一次（1800000毫秒），与缓存时间一致
        long period = 30 * 60 * 1000;
        
        // 立即执行一次，然后每30分钟执行一次
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                logger.info("开始更新天气数据");
                updateWeatherData();
            }
        }, 0, period);
        
        logger.info("天气数据更新定时任务已启动，每30分钟执行一次");
    }
    
    /**
     * 停止天气数据更新定时任务
     */
    private void stopWeatherUpdateTask() {
        if (timer != null) {
            timer.cancel();
            logger.info("天气数据更新定时任务已停止");
        }
    }
    
    /**
     * 更新天气数据
     */
    private void updateWeatherData() {
        try {
            // 获取最新天气数据（会自动缓存）
            Weather weather = weatherService.refreshWeather();
            if (weather != null) {
                // 更新ServletContext中的天气数据
                ServletContext context = getServletContext();
                if (context != null) {
                    context.setAttribute("weatherData", weather);
                    logger.info("天气数据已更新: {}", weather);
                }
            }
        } catch (Exception e) {
            logger.error("更新天气数据失败", e);
        }
    }
    
    /**
     * 获取ServletContext
     * @return ServletContext对象
     */
    private ServletContext getServletContext() {
        return this.servletContext;
    }
}
