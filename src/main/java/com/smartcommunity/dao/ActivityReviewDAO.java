package com.smartcommunity.dao;

import com.smartcommunity.model.ActivityReview;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 活动评价DAO接口
 * 定义活动评价数据的访问方法
 */
public interface ActivityReviewDAO extends BaseDAO<ActivityReview> {
    /**
     * 根据活动ID查询评价列表
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 评价列表
     * @throws SQLException SQLException
     */
    List<ActivityReview> selectByActivityId(Connection conn, Long activityId, Integer limit, Integer offset) throws SQLException;

    /**
     * 根据用户ID查询评价列表
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 评价列表
     * @throws SQLException SQLException
     */
    List<ActivityReview> selectByUserId(Connection conn, Long userId, Integer limit, Integer offset) throws SQLException;

    /**
     * 根据活动ID和用户ID查询评价记录
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 评价记录
     * @throws SQLException SQLException
     */
    ActivityReview selectByActivityIdAndUserId(Connection conn, Long activityId, Long userId) throws SQLException;

    /**
     * 根据活动ID统计评价数量
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @return 评价数量
     * @throws SQLException SQLException
     */
    long countByActivityId(Connection conn, Long activityId) throws SQLException;

    /**
     * 根据活动ID计算平均评分
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @return 平均评分
     * @throws SQLException SQLException
     */
    double getAverageRatingByActivityId(Connection conn, Long activityId) throws SQLException;
}