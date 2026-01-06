package com.smartcommunity.service;

import com.smartcommunity.model.Activity;
import com.smartcommunity.model.ActivitySign;
import com.smartcommunity.model.ActivityPhoto;
import com.smartcommunity.model.ActivityReview;

import java.sql.SQLException;
import java.util.List;

/**
 * 活动服务接口
 */
public interface ActivityService {
    /**
     * 发布活动
     * @param activity 活动对象
     * @param creatorId 创建者ID
     * @param creatorType 创建者类型
     * @return 活动ID
     * @throws SQLException SQLException
     */
    Long publishActivity(Activity activity, Long creatorId, Integer creatorType) throws SQLException;

    /**
     * 根据ID获取活动
     * @param id 活动ID
     * @return 活动对象
     * @throws SQLException SQLException
     */
    Activity getActivityById(Long id) throws SQLException;

    /**
     * 获取活动列表
     * @param status 活动状态（可为null）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 活动列表
     * @throws SQLException SQLException
     */
    List<Activity> getActivityList(Integer status, Integer limit, Integer offset) throws SQLException;

    /**
     * 根据创建者获取活动列表
     * @param creatorId 创建者ID
     * @param creatorType 创建者类型
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 活动列表
     * @throws SQLException SQLException
     */
    List<Activity> getActivityListByCreator(Long creatorId, Integer creatorType, Integer limit, Integer offset) throws SQLException;

    /**
     * 更新活动状态
     * @param id 活动ID
     * @param status 活动状态
     * @param updaterId 更新者ID
     * @return 是否更新成功
     * @throws SQLException SQLException
     */
    boolean updateActivityStatus(Long id, Integer status, Long updaterId) throws SQLException;

    /**
     * 更新活动信息
     * @param activity 活动对象
     * @param updaterId 更新者ID
     * @return 是否更新成功
     * @throws SQLException SQLException
     */
    boolean updateActivity(Activity activity, Long updaterId) throws SQLException;

    /**
     * 删除活动
     * @param id 活动ID
     * @return 是否删除成功
     * @throws SQLException SQLException
     */
    boolean deleteActivity(Long id) throws SQLException;

    /**
     * 统计活动数量
     * @param status 活动状态（可为null）
     * @return 活动数量
     * @throws SQLException SQLException
     */
    long countActivities(Integer status) throws SQLException;

    /**
     * 统计创建者的活动数量
     * @param creatorId 创建者ID
     * @param creatorType 创建者类型
     * @return 活动数量
     * @throws SQLException SQLException
     */
    long countActivitiesByCreator(Long creatorId, Integer creatorType) throws SQLException;

    /**
     * 用户报名活动
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 是否报名成功
     * @throws SQLException SQLException
     */
    boolean signUpActivity(Long activityId, Long userId) throws SQLException;

    /**
     * 取消报名活动
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 是否取消成功
     * @throws SQLException SQLException
     */
    boolean cancelSignUp(Long activityId, Long userId) throws SQLException;

    /**
     * 检查用户是否已报名活动
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 是否已报名
     * @throws SQLException SQLException
     */
    boolean checkUserSignUp(Long activityId, Long userId) throws SQLException;

    /**
     * 获取活动报名列表
     * @param activityId 活动ID
     * @param signStatus 报名状态（可为null）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 报名列表
     * @throws SQLException SQLException
     */
    List<ActivitySign> getActivitySigns(Long activityId, Integer signStatus, Integer limit, Integer offset) throws SQLException;

    /**
     * 获取用户报名列表
     * @param userId 用户ID
     * @param signStatus 报名状态（可为null）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 报名列表
     * @throws SQLException SQLException
     */
    List<ActivitySign> getUserActivitySigns(Long userId, Integer signStatus, Integer limit, Integer offset) throws SQLException;

    /**
     * 统计活动报名人数
     * @param activityId 活动ID
     * @param signStatus 报名状态（可为null）
     * @return 报名人数
     * @throws SQLException SQLException
     */
    long countActivitySigns(Long activityId, Integer signStatus) throws SQLException;
    
    /**
     * 根据活动ID和用户ID获取报名记录
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 报名记录
     * @throws SQLException SQLException
     */
    ActivitySign getActivitySign(Long activityId, Long userId) throws SQLException;
    
    /**
     * 用户签到活动
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 是否签到成功
     * @throws SQLException SQLException
     */
    boolean signIn(Long activityId, Long userId) throws SQLException;

    /**
     * 上传活动照片
     * @param activityId 活动ID
     * @param photoUrl 照片URL
     * @param description 照片描述
     * @param creatorId 创建者ID
     * @return 照片ID
     * @throws SQLException SQLException
     */
    Long uploadActivityPhoto(Long activityId, String photoUrl, String description, Long creatorId) throws SQLException;

    /**
     * 获取活动照片列表
     * @param activityId 活动ID
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 照片列表
     * @throws SQLException SQLException
     */
    List<ActivityPhoto> getActivityPhotos(Long activityId, Integer limit, Integer offset) throws SQLException;

    /**
     * 删除活动照片
     * @param photoId 照片ID
     * @param userId 用户ID
     * @return 是否删除成功
     * @throws SQLException SQLException
     */
    boolean deleteActivityPhoto(Long photoId, Long userId) throws SQLException;

    /**
     * 添加活动评价
     * @param activityId 活动ID
     * @param userId 用户ID
     * @param rating 评分（1-5分）
     * @param comment 评价内容
     * @return 评价ID
     * @throws SQLException SQLException
     */
    Long addActivityReview(Long activityId, Long userId, Integer rating, String comment) throws SQLException;

    /**
     * 更新活动评价
     * @param reviewId 评价ID
     * @param userId 用户ID
     * @param rating 评分（1-5分）
     * @param comment 评价内容
     * @return 是否更新成功
     * @throws SQLException SQLException
     */
    boolean updateActivityReview(Long reviewId, Long userId, Integer rating, String comment) throws SQLException;

    /**
     * 获取活动评价列表
     * @param activityId 活动ID
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 评价列表
     * @throws SQLException SQLException
     */
    List<ActivityReview> getActivityReviews(Long activityId, Integer limit, Integer offset) throws SQLException;

    /**
     * 获取活动平均评分
     * @param activityId 活动ID
     * @return 平均评分
     * @throws SQLException SQLException
     */
    double getActivityAverageRating(Long activityId) throws SQLException;

    /**
     * 检查用户是否可以评价活动
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 是否可以评价
     * @throws SQLException SQLException
     */
    boolean canUserReview(Long activityId, Long userId) throws SQLException;

    /**
     * 获取活动签到记录
     * @param activityId 活动ID
     * @return 签到记录列表
     * @throws SQLException SQLException
     */
    List<ActivitySign> getActivityCheckinRecords(Long activityId) throws SQLException;

    /**
     * 根据用户ID获取用户名
     * @param userId 用户ID
     * @return 用户名
     * @throws SQLException SQLException
     */
    String getUserNameById(Long userId) throws SQLException;
}