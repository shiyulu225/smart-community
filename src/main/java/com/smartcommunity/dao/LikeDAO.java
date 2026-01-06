package com.smartcommunity.dao;

import com.smartcommunity.model.Like;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 点赞DAO接口
 */
public interface LikeDAO extends BaseDAO<Like> {
    
    /**
     * 根据用户ID和动态ID查询点赞记录
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param momentId 动态ID
     * @return 点赞记录
     * @throws SQLException SQLException
     */
    Like selectByUserIdAndMomentId(Connection conn, Long userId, Long momentId) throws SQLException;
    
    /**
     * 根据动态ID查询点赞记录列表
     * @param conn 数据库连接
     * @param momentId 动态ID
     * @return 点赞记录列表
     * @throws SQLException SQLException
     */
    List<Like> selectByMomentId(Connection conn, Long momentId) throws SQLException;
    
    /**
     * 根据用户ID查询点赞记录列表
     * @param conn 数据库连接
     * @param userId 用户ID
     * @return 点赞记录列表
     * @throws SQLException SQLException
     */
    List<Like> selectByUserId(Connection conn, Long userId) throws SQLException;
    
    /**
     * 根据动态ID统计点赞数
     * @param conn 数据库连接
     * @param momentId 动态ID
     * @return 点赞数
     * @throws SQLException SQLException
     */
    long countByMomentId(Connection conn, Long momentId) throws SQLException;
    
    /**
     * 根据用户ID和动态ID删除点赞记录
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param momentId 动态ID
     * @return 删除的记录数
     * @throws SQLException SQLException
     */
    int deleteByUserIdAndMomentId(Connection conn, Long userId, Long momentId) throws SQLException;
}
