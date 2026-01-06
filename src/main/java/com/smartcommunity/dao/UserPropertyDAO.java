package com.smartcommunity.dao;

import com.smartcommunity.model.UserProperty;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 物业费DAO接口
 * 定义物业费数据的访问方法
 */
public interface UserPropertyDAO extends BaseDAO<UserProperty> {
    /**
     * 根据用户ID查询物业费记录
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param status 状态（可为null）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 物业费记录列表
     * @throws SQLException SQLException
     */
    List<UserProperty> selectByUserId(Connection conn, Long userId, Integer status, Integer limit, Integer offset) throws SQLException;

    /**
     * 查询用户未缴的物业费
     * @param conn 数据库连接
     * @param userId 用户ID
     * @return 未缴物业费记录列表
     * @throws SQLException SQLException
     */
    List<UserProperty> selectUnpaidByUserId(Connection conn, Long userId) throws SQLException;

    /**
     * 更新物业费缴纳状态
     * @param conn 数据库连接
     * @param id 物业费ID
     * @param paymentStatus 缴纳状态
     * @param paymentTime 缴纳时间
     * @param updaterId 更新者ID
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int updatePaymentStatus(Connection conn, Long id, int paymentStatus, java.util.Date paymentTime, Long updaterId) throws SQLException;

    /**
     * 根据用户ID统计物业费记录数
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param status 状态（可为null）
     * @return 记录数
     * @throws SQLException SQLException
     */
    long countByUserId(Connection conn, Long userId, Integer status) throws SQLException;
}