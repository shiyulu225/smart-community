package com.smartcommunity.dao;

import com.smartcommunity.model.Activity;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 活动DAO接口
 * 定义活动数据的访问方法
 */
public interface ActivityDAO extends BaseDAO<Activity> {
    /**
     * 根据状态查询活动列表
     * @param conn 数据库连接
     * @param status 活动状态（可为null）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 活动列表
     * @throws SQLException SQLException
     */
    List<Activity> selectByStatus(Connection conn, Integer status, Integer limit, Integer offset) throws SQLException;

    /**
     * 根据创建者ID查询活动列表
     * @param conn 数据库连接
     * @param creatorId 创建者ID
     * @param creatorType 创建者类型
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 活动列表
     * @throws SQLException SQLException
     */
    List<Activity> selectByCreatorId(Connection conn, Long creatorId, Integer creatorType, Integer limit, Integer offset) throws SQLException;

    /**
     * 更新活动状态
     * @param conn 数据库连接
     * @param id 活动ID
     * @param status 活动状态
     * @param updaterId 更新者ID
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int updateStatus(Connection conn, Long id, Integer status, Long updaterId) throws SQLException;

    /**
     * 更新当前报名人数
     * @param conn 数据库连接
     * @param id 活动ID
     * @param currentParticipants 当前报名人数
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int updateCurrentParticipants(Connection conn, Long id, Integer currentParticipants) throws SQLException;

    /**
     * 根据状态统计活动数量
     * @param conn 数据库连接
     * @param status 活动状态（可为null）
     * @return 活动数量
     * @throws SQLException SQLException
     */
    long countByStatus(Connection conn, Integer status) throws SQLException;

    /**
     * 根据创建者ID统计活动数量
     * @param conn 数据库连接
     * @param creatorId 创建者ID
     * @param creatorType 创建者类型
     * @return 活动数量
     * @throws SQLException SQLException
     */
    long countByCreatorId(Connection conn, Long creatorId, Integer creatorType) throws SQLException;
}