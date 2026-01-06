package com.smartcommunity.dao;

import com.smartcommunity.model.ActivitySign;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 活动报名DAO接口
 * 定义活动报名数据的访问方法
 */
public interface ActivitySignDAO extends BaseDAO<ActivitySign> {
    /**
     * 根据活动ID查询报名列表
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @param status 报名状态（可为null）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 报名列表
     * @throws SQLException SQLException
     */
    List<ActivitySign> selectByActivityId(Connection conn, Long activityId, Integer status, Integer limit, Integer offset) throws SQLException;

    /**
     * 根据用户ID查询报名列表
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param status 报名状态（可为null）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 报名列表
     * @throws SQLException SQLException
     */
    List<ActivitySign> selectByUserId(Connection conn, Long userId, Integer status, Integer limit, Integer offset) throws SQLException;

    /**
     * 根据活动ID和用户ID查询报名记录
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 报名记录
     * @throws SQLException SQLException
     */
    ActivitySign selectByActivityIdAndUserId(Connection conn, Long activityId, Long userId) throws SQLException;

    /**
     * 更新报名状态
     * @param conn 数据库连接
     * @param id 报名ID
     * @param status 报名状态
     * @param updaterId 更新者ID
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int updateSignStatus(Connection conn, Long id, Integer status, Long updaterId) throws SQLException;

    /**
     * 根据活动ID统计报名人数
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @param status 报名状态（可为null）
     * @return 报名人数
     * @throws SQLException SQLException
     */
    long countByActivityId(Connection conn, Long activityId, Integer status) throws SQLException;

    /**
     * 根据用户ID统计报名人数
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param status 报名状态（可为null）
     * @return 报名人数
     * @throws SQLException SQLException
     */
    long countByUserId(Connection conn, Long userId, Integer status) throws SQLException;

    /**
     * 更新签到时间
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @param userId 用户ID
     * @param checkinTime 签到时间
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int updateCheckinTime(Connection conn, Long activityId, Long userId, Date checkinTime) throws SQLException;

    /**
     * 根据活动ID查询已签到的用户列表
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @return 已签到的用户列表
     * @throws SQLException SQLException
     */
    List<ActivitySign> selectCheckedInByActivityId(Connection conn, Long activityId) throws SQLException;
}