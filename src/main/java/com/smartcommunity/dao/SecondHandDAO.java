package com.smartcommunity.dao;

import com.smartcommunity.model.SecondHand;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 二手市场物品DAO接口
 * 定义二手市场物品数据的访问方法
 */
public interface SecondHandDAO extends BaseDAO<SecondHand> {
    /**
     * 根据ID查询二手物品
     * @param conn 数据库连接
     * @param id 物品ID
     * @return 二手物品对象
     * @throws SQLException SQLException
     */
    SecondHand selectById(Connection conn, Long id) throws SQLException;

    /**
     * 根据条件查询二手物品列表
     * @param conn 数据库连接
     * @param category 分类（可为null）
     * @param minPrice 最低价格（可为null）
     * @param maxPrice 最高价格（可为null）
     * @param status 状态（可为null，0:在售,1:已售出）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 二手物品列表
     * @throws SQLException SQLException
     */
    List<SecondHand> selectByCondition(Connection conn, String category, Double minPrice, Double maxPrice, Integer status, Integer limit, Integer offset) throws SQLException;

    /**
     * 根据条件统计二手物品数量
     * @param conn 数据库连接
     * @param category 分类（可为null）
     * @param minPrice 最低价格（可为null）
     * @param maxPrice 最高价格（可为null）
     * @param status 状态（可为null，0:在售,1:已售出）
     * @return 物品数量
     * @throws SQLException SQLException
     */
    long countByCondition(Connection conn, String category, Double minPrice, Double maxPrice, Integer status) throws SQLException;

    /**
     * 根据用户ID查询发布的二手物品
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param status 状态（可为null，0:在售,1:已售出）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 二手物品列表
     * @throws SQLException SQLException
     */
    List<SecondHand> selectByUserId(Connection conn, Long userId, Integer status, Integer limit, Integer offset) throws SQLException;

    /**
     * 更新二手物品状态
     * @param conn 数据库连接
     * @param id 物品ID
     * @param status 状态（0:在售,1:已售出）
     * @param updaterId 更新者ID
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int updateStatus(Connection conn, Long id, int status, Long updaterId) throws SQLException;
}