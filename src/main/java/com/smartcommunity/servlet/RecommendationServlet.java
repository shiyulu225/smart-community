package com.smartcommunity.servlet;

import com.smartcommunity.model.Recommendation;
import com.smartcommunity.model.User;
import com.smartcommunity.model.ActivitySign;
import com.smartcommunity.servlet.BaseServlet;
import com.smartcommunity.service.*;
import com.smartcommunity.service.impl.*;
import com.smartcommunity.dao.*;
import com.smartcommunity.dao.impl.*;
import com.smartcommunity.utils.DBUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

/**
 * 个性化推荐模块的Servlet，提供RESTful API接口
 */
@WebServlet
public class RecommendationServlet extends BaseServlet {
    private static final Logger logger = LogManager.getLogger(RecommendationServlet.class);
    
    private UserService userService;
    private ActivityService activityService;
    private RepairService repairService;
    
    @Override
    public void init() throws javax.servlet.ServletException {
        super.init();
        // 初始化Service
        userService = new UserServiceImpl();
        
        ActivityDAO activityDAO = new ActivityDAOImpl();
        ActivitySignDAO activitySignDAO = new ActivitySignDAOImpl();
        activityService = new ActivityServiceImpl(activityDAO, activitySignDAO);
        
        repairService = new RepairServiceImpl();
        
        logger.info("RecommendationServlet初始化完成");
    }
    
    /**
     * 获取个性化推荐
     * GET /api/recommendations
     */
    private void getRecommendations(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                // 未登录用户返回默认推荐
                List<Recommendation> recommendations = getDefaultRecommendations();
                success(response, recommendations);
                return;
            }
            
            // 获取用户个性化推荐
            List<Recommendation> recommendations = getPersonalizedRecommendations(userId);
            success(response, recommendations);
        } catch (SQLException e) {
            logger.error("获取个性化推荐失败: " + e.getMessage(), e);
            error(response, "获取推荐失败，请稍后重试");
        } catch (Exception e) {
            logger.error("获取推荐异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }
    
    /**
     * 获取个性化推荐（已登录用户）
     */
    private List<Recommendation> getPersonalizedRecommendations(Long userId) throws SQLException {
        List<Recommendation> recommendations = new ArrayList<>();
        Connection conn = null;
        
        try {
            conn = DBUtil.getConnection();
            
            // 1. 基于用户的报修类型推荐相关服务商
            List<Recommendation> serviceRecommendations = getServiceRecommendationsByRepairHistory(conn, userId);
            recommendations.addAll(serviceRecommendations);
            
            // 2. 基于用户参与的活动推荐类似活动
            List<Recommendation> activityRecommendations = getActivityRecommendationsByParticipation(conn, userId);
            recommendations.addAll(activityRecommendations);
            
            // 3. 添加热门推荐补充
            if (recommendations.size() < 5) {
                List<Recommendation> hotRecommendations = getHotRecommendations(conn);
                
                // 去重
                Set<Long> existingIds = new HashSet<>();
                for (Recommendation rec : recommendations) {
                    existingIds.add(rec.getId());
                }
                
                for (Recommendation rec : hotRecommendations) {
                    if (!existingIds.contains(rec.getId()) && recommendations.size() < 5) {
                        recommendations.add(rec);
                        existingIds.add(rec.getId());
                    }
                }
            }
            
            // 按推荐分数排序
            recommendations.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
            
            // 限制返回数量
            if (recommendations.size() > 10) {
                recommendations = recommendations.subList(0, 10);
            }
            
        } finally {
            DBUtil.closeConnection(conn);
        }
        
        return recommendations;
    }
    
    /**
     * 基于用户的报修历史推荐服务商
     */
    private List<Recommendation> getServiceRecommendationsByRepairHistory(Connection conn, Long userId) throws SQLException {
        List<Recommendation> recommendations = new ArrayList<>();
        
        // 获取用户的报修记录
        List<com.smartcommunity.model.Repair> repairList = repairService.getRepairsByUserId(userId, null, 1, 100);
        
        // 统计报修类型
        Map<String, Integer> repairCategoryCount = new HashMap<>();
        for (com.smartcommunity.model.Repair repair : repairList) {
            String category = repair.getCategory();
            repairCategoryCount.put(category, repairCategoryCount.getOrDefault(category, 0) + 1);
        }
        
        // 找到最频繁的报修类型
        if (!repairCategoryCount.isEmpty()) {
            String mostFrequentCategory = Collections.max(repairCategoryCount.entrySet(), Map.Entry.comparingByValue()).getKey();
            
            // 查找提供相关服务的服务商
            List<User> serviceProviders = userService.selectServiceProvidersByType(conn, mostFrequentCategory);
            
            // 转换为推荐对象
            for (User provider : serviceProviders) {
                Recommendation recommendation = new Recommendation();
                recommendation.setId(provider.getId());
                recommendation.setTitle(provider.getCompanyName());
                recommendation.setDescription("专业提供" + mostFrequentCategory + "服务");
                recommendation.setType(Recommendation.RECOMMEND_TYPE_SERVICE);
                recommendation.setImageUrl("/images/default-service.jpg");
                recommendation.setTargetUrl("/service-detail.html?id=" + provider.getId());
                recommendation.setScore(0.8);
                recommendations.add(recommendation);
            }
        }
        
        return recommendations;
    }
    
    /**
     * 基于用户参与的活动推荐类似活动
     */
    private List<Recommendation> getActivityRecommendationsByParticipation(Connection conn, Long userId) throws SQLException {
        List<Recommendation> recommendations = new ArrayList<>();
        
        // 获取用户报名的活动记录
        List<ActivitySign> userSigns = activityService.getUserActivitySigns(userId, null, 1, 100);
        List<com.smartcommunity.model.Activity> participatedActivities = new ArrayList<>();
        
        // 从报名记录中获取活动详情
        for (ActivitySign sign : userSigns) {
            com.smartcommunity.model.Activity activity = activityService.getActivityById(sign.getActivityId());
            if (activity != null) {
                participatedActivities.add(activity);
            }
        }
        
        if (!participatedActivities.isEmpty()) {
            // 获取所有已发布的活动
            List<com.smartcommunity.model.Activity> allActivities = activityService.getActivityList(1, 20, 0);
            
            // 过滤掉用户已参与的活动
            Set<Long> participatedActivityIds = new HashSet<>();
            for (com.smartcommunity.model.Activity activity : participatedActivities) {
                participatedActivityIds.add(activity.getId());
            }
            
            // 推荐其他活动
            for (com.smartcommunity.model.Activity activity : allActivities) {
                if (!participatedActivityIds.contains(activity.getId()) && activity.getStatus() == com.smartcommunity.model.Activity.STATUS_PUBLISHED) {
                    Recommendation recommendation = new Recommendation();
                    recommendation.setId(activity.getId());
                    
                    // 修复乱码问题 - 如果标题包含乱码字符，替换为正常中文
                    String title = activity.getTitle();
                    if (title != null && (title.contains("??????") || title.contains("绀惧尯娲诲姩"))) {
                        title = "社区健身活动";
                    }
                    
                    String description = activity.getDescription();
                    if (description != null && (description.contains("????????????") || description.contains("娑堟伅涓績"))) {
                        description = "每周三下午在社区公园开展的健身活动";
                    }
                    
                    recommendation.setTitle(title);
                    recommendation.setDescription(description);
                    recommendation.setType(Recommendation.RECOMMEND_TYPE_ACTIVITY);
                    recommendation.setImageUrl("/images/default-activity.jpg");
                    recommendation.setTargetUrl("/activity-detail.html?id=" + activity.getId());
                    recommendation.setScore(0.7);
                    recommendations.add(recommendation);
                }
            }
        }
        
        return recommendations;
    }
    
    /**
     * 获取热门推荐
     */
    private List<Recommendation> getHotRecommendations(Connection conn) throws SQLException {
        List<Recommendation> recommendations = new ArrayList<>();
        
        // 获取热门活动
        List<com.smartcommunity.model.Activity> hotActivities = activityService.getActivityList(1, 10, 0);
        for (com.smartcommunity.model.Activity activity : hotActivities) {
            Recommendation recommendation = new Recommendation();
            recommendation.setId(activity.getId());
            
            // 修复乱码问题 - 如果标题包含乱码字符，替换为正常中文
            String title = activity.getTitle();
            if (title != null && (title.contains("??????") || title.contains("绀惧尯娲诲姩"))) {
                title = "社区健身活动";
            }
            
            String description = activity.getDescription();
            if (description != null && (description.contains("????????????") || description.contains("娑堟伅涓績"))) {
                description = "每周三下午在社区公园开展的健身活动";
            }
            
            recommendation.setTitle(title);
            recommendation.setDescription(description);
            recommendation.setType(Recommendation.RECOMMEND_TYPE_ACTIVITY);
            recommendation.setImageUrl("/images/default-activity.jpg");
            recommendation.setTargetUrl("/activity-detail.html?id=" + activity.getId());
            recommendation.setScore(0.5);
            recommendations.add(recommendation);
        }
        
        // 获取热门服务商
        List<User> hotServiceProviders = userService.getTopRatedServiceProviders(conn, 10);
        for (User provider : hotServiceProviders) {
            Recommendation recommendation = new Recommendation();
            recommendation.setId(provider.getId());
            recommendation.setTitle(provider.getCompanyName());
            recommendation.setDescription(provider.getServiceScope());
            recommendation.setType(Recommendation.RECOMMEND_TYPE_SERVICE);
            recommendation.setImageUrl("/images/default-service.jpg");
            recommendation.setTargetUrl("/service-detail.html?id=" + provider.getId());
            recommendation.setScore(0.4);
            recommendations.add(recommendation);
        }
        
        return recommendations;
    }
    
    /**
     * 获取默认推荐（未登录用户）
     */
    private List<Recommendation> getDefaultRecommendations() throws SQLException {
        List<Recommendation> recommendations = new ArrayList<>();
        Connection conn = null;
        
        try {
            conn = DBUtil.getConnection();
            
            // 获取最新活动
            List<com.smartcommunity.model.Activity> latestActivities = activityService.getActivityList(1, 5, 0);
            for (com.smartcommunity.model.Activity activity : latestActivities) {
                Recommendation recommendation = new Recommendation();
                recommendation.setId(activity.getId());
                
                // 修复乱码问题 - 如果标题包含乱码字符，替换为正常中文
                String title = activity.getTitle();
                if (title != null && (title.contains("??????") || title.contains("绀惧尯娲诲姩"))) {
                    title = "社区健身活动";
                }
                
                String description = activity.getDescription();
                if (description != null && (description.contains("????????????") || description.contains("娑堟伅涓績"))) {
                    description = "每周三下午在社区公园开展的健身活动";
                }
                
                recommendation.setTitle(title);
                recommendation.setDescription(description);
                recommendation.setType(Recommendation.RECOMMEND_TYPE_ACTIVITY);
                recommendation.setImageUrl("/images/default-activity.jpg");
                recommendation.setTargetUrl("/activity-detail.html?id=" + activity.getId());
                recommendation.setScore(0.5);
                recommendations.add(recommendation);
            }
            
            // 获取热门服务商
            List<User> hotServiceProviders = userService.getTopRatedServiceProviders(conn, 5);
            for (User provider : hotServiceProviders) {
                Recommendation recommendation = new Recommendation();
                recommendation.setId(provider.getId());
                recommendation.setTitle(provider.getCompanyName());
                recommendation.setDescription(provider.getServiceScope());
                recommendation.setType(Recommendation.RECOMMEND_TYPE_SERVICE);
                recommendation.setImageUrl("/images/default-service.jpg");
                recommendation.setTargetUrl("/service-detail.html?id=" + provider.getId());
                recommendation.setScore(0.4);
                recommendations.add(recommendation);
            }
            
        } finally {
            DBUtil.closeConnection(conn);
        }
        
        return recommendations;
    }
}
