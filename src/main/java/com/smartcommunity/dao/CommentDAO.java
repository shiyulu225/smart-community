package com.smartcommunity.dao;

import com.smartcommunity.model.Comment;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 评论DAO接口
 */
public interface CommentDAO extends BaseDAO<Comment> {
    
    /**
     * 根据动态ID查询评论列表（分页）
     * @param conn 数据库连接
     * @param momentId 动态ID
     * @param start 起始位置
     * @param pageSize 每页大小
     * @return 评论列表
     * @throws SQLException SQLException
     */
    List<Comment> selectByMomentId(Connection conn, Long momentId, int start, int pageSize) throws SQLException;
    
    /**
     * 根据用户ID查询评论列表（分页）
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param start 起始位置
     * @param pageSize 每页大小
     * @return 评论列表
     * @throws SQLException SQLException
     */
    List<Comment> selectByUserId(Connection conn, Long userId, int start, int pageSize) throws SQLException;
    
    /**
     * 根据父评论ID查询回复列表
     * @param conn 数据库连接
     * @param parentId 父评论ID
     * @return 回复列表
     * @throws SQLException SQLException
     */
    List<Comment> selectByParentId(Connection conn, Long parentId) throws SQLException;
    
    /**
     * 根据动态ID统计评论数
     * @param conn 数据库连接
     * @param momentId 动态ID
     * @return 评论数
     * @throws SQLException SQLException
     */
    long countByMomentId(Connection conn, Long momentId) throws SQLException;
    
    /**
     * 根据父评论ID统计回复数
     * @param conn 数据库连接
     * @param parentId 父评论ID
     * @return 回复数
     * @throws SQLException SQLException
     */
    long countByParentId(Connection conn, Long parentId) throws SQLException;
}
