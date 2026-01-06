package com.smartcommunity.dao;

import com.smartcommunity.model.Repair;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 报修DAO接口
 * 定义报修数据的访问方法
 */
public interface RepairDAO extends BaseDAO<Repair> {
    /**
     * 根据用户ID查询报修记录
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param status 状态（可为null）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 报修记录列表
     * @throws SQLException SQLException
     */
    List<Repair> selectByUserId(Connection conn, Long userId, Integer status, Integer limit, Integer offset) throws SQLException;

    /**
     * 根据状态查询报修记录
     * @param conn 数据库连接
     * @param status 状态
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 报修记录列表
     * @throws SQLException SQLException
     */
    List<Repair> selectByStatus(Connection conn, Integer status, Integer limit, Integer offset) throws SQLException;

    /**
     * 查询所有报修记录
     * @param conn 数据库连接
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 报修记录列表
     * @throws SQLException SQLException
     */
    List<Repair> selectAll(Connection conn, Integer limit, Integer offset, Integer status) throws SQLException;

    /**
     * 统计用户的报修记录数
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param status 状态（可为null）
     * @return 记录数
     * @throws SQLException SQLException
     */
    long countByUserId(Connection conn, Long userId, Integer status) throws SQLException;

    /**
     * 根据状态统计报修记录数
     * @param conn 数据库连接
     * @param status 状态（可为null）
     * @return 记录数
     * @throws SQLException SQLException
     */
    long countByStatus(Connection conn, Integer status) throws SQLException;

    /**
     * 统计所有报修记录数
     * @param conn 数据库连接
     * @return 记录数
     * @throws SQLException SQLException
     */
    long countAll(Connection conn, Integer status) throws SQLException;

    /**
     * 更新报修状态
     * @param conn 数据库连接
     * @param repairId 报修ID
     * @param status 新状态
     * @param updaterId 更新者ID
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int updateStatus(Connection conn, Long repairId, int status, Long updaterId) throws SQLException;

    /**
     * 指派报修给服务商
     * @param conn 数据库连接
     * @param repairId 报修ID
     * @param serviceProviderId 服务商ID
     * @param updaterId 更新者ID
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int assignTo(Connection conn, Long repairId, Long serviceProviderId, Long updaterId) throws SQLException;

    /**
     * 根据报修ID查询报修详情
     * @param conn 数据库连接
     * @param repairId 报修ID
     * @return 报修详情
     * @throws SQLException SQLException
     */
    Repair selectById(Connection conn, Long repairId) throws SQLException;

    /**
     * 更新报修评价
     * @param conn 数据库连接
     * @param repairId 报修ID
     * @param evaluationContent 评价内容
     * @param evaluationScore 评价分数
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int updateEvaluation(Connection conn, Long repairId, String evaluationContent, Integer evaluationScore) throws SQLException;

    /**
     * 根据指派的服务商ID查询报修记录
     * @param conn 数据库连接
     * @param assignedTo 指派的服务商ID
     * @param status 状态（可为null）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 报修记录列表
     * @throws SQLException SQLException
     */
    List<Repair> selectByAssignedTo(Connection conn, Long assignedTo, Integer status, Integer limit, Integer offset) throws SQLException;

    /**
     * 统计指派给指定服务商的报修记录数
     * @param conn 数据库连接
     * @param assignedTo 指派的服务商ID
     * @param status 状态（可为null）
     * @return 记录数
     * @throws SQLException SQLException
     */
    long countByAssignedTo(Connection conn, Long assignedTo, Integer status) throws SQLException;
}