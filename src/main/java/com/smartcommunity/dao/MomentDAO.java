package com.smartcommunity.dao;

import com.smartcommunity.model.Moment;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 邻里圈动态DAO接口
 */
public interface MomentDAO extends BaseDAO<Moment> {
    
    /**
     * 分页查询动态列表
     * @param conn 数据库连接
     * @param start 起始位置
     * @param pageSize 每页大小
     * @return 动态列表
     * @throws SQLException SQLException
     */
    List<Moment> selectByPage(Connection conn, int start, int pageSize) throws SQLException;
    
    /**
     * 根据用户ID查询动态列表
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param start 起始位置
     * @param pageSize 每页大小
     * @return 动态列表
     * @throws SQLException SQLException
     */
    List<Moment> selectByUserId(Connection conn, Long userId, int start, int pageSize) throws SQLException;
    
    /**
     * 更新动态的点赞数
     * @param conn 数据库连接
     * @param id 动态ID
     * @param increment 是否增加（true为增加，false为减少）
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int updateLikeCount(Connection conn, Long id, boolean increment) throws SQLException;
    
    /**
     * 更新动态的评论数
     * @param conn 数据库连接
     * @param id 动态ID
     * @param increment 是否增加（true为增加，false为减少）
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    int updateCommentCount(Connection conn, Long id, boolean increment) throws SQLException;
}
