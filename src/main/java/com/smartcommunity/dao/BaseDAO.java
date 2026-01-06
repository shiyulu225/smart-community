package com.smartcommunity.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * 基础DAO接口
 * 定义通用的数据库操作方法
 * @param <T> 实体类型
 */
public interface BaseDAO<T> {
    /**
     * 插入数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    int insert(Connection conn, T entity) throws SQLException;

    /**
     * 根据ID删除数据
     * @param conn 数据库连接
     * @param id 主键ID
     * @return 删除的记录数
     * @throws SQLException SQLException
     */
    int deleteById(Connection conn, Long id) throws SQLException;

    /**
     * 更新数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int update(Connection conn, T entity) throws SQLException;

    /**
     * 根据ID查询数据
     * @param conn 数据库连接
     * @param id 主键ID
     * @return 实体对象
     * @throws SQLException SQLException
     */
    T selectById(Connection conn, Long id) throws SQLException;

    /**
     * 查询所有数据
     * @param conn 数据库连接
     * @return 实体对象列表
     * @throws SQLException SQLException
     */
    List<T> selectAll(Connection conn) throws SQLException;

    /**
     * 根据条件查询记录数
     * @param conn 数据库连接
     * @param sql SQL语句
     * @param args 参数数组
     * @return 记录数
     * @throws SQLException SQLException
     */
    long getCount(Connection conn, String sql, Object... args) throws SQLException;

    /**
     * 根据条件查询数据
     * @param conn 数据库连接
     * @param sql SQL语句
     * @param args 参数数组
     * @return 实体对象列表
     * @throws SQLException SQLException
     */
    List<T> query(Connection conn, String sql, Object... args) throws SQLException;

    /**
     * 关闭资源
     * @param conn Connection
     * @param ps PreparedStatement
     * @param rs ResultSet
     */
    void closeResource(Connection conn, PreparedStatement ps, ResultSet rs);
}