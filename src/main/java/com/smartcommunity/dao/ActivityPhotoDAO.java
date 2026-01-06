package com.smartcommunity.dao;

import com.smartcommunity.model.ActivityPhoto;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 活动照片DAO接口
 * 定义活动照片数据的访问方法
 */
public interface ActivityPhotoDAO extends BaseDAO<ActivityPhoto> {
    /**
     * 根据活动ID查询照片列表
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 照片列表
     * @throws SQLException SQLException
     */
    List<ActivityPhoto> selectByActivityId(Connection conn, Long activityId, Integer limit, Integer offset) throws SQLException;

    /**
     * 根据活动ID统计照片数量
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @return 照片数量
     * @throws SQLException SQLException
     */
    long countByActivityId(Connection conn, Long activityId) throws SQLException;
}