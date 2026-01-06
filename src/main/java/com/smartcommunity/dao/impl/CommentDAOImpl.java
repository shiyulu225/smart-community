package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.CommentDAO;
import com.smartcommunity.model.Comment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 评论DAO实现类
 */
public class CommentDAOImpl extends BaseDAOImpl<Comment> implements CommentDAO {
    private static final Logger logger = LogManager.getLogger(CommentDAOImpl.class);

    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO `comment` (user_id, moment_id, content, parent_id, " +
            "create_time, update_time, deleted, version) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String DELETE_SQL = "DELETE FROM `comment` WHERE id = ?";

    private static final String UPDATE_SQL = "UPDATE `comment` SET content = ?, parent_id = ?, " +
            "update_time = ?, version = version + 1 WHERE id = ? AND version = ?";

    private static final String SELECT_BY_ID_SQL = "SELECT * FROM `comment` WHERE id = ? AND deleted = 0";

    private static final String SELECT_ALL_SQL = "SELECT * FROM `comment` WHERE deleted = 0 ORDER BY create_time DESC";

    private static final String SELECT_BY_MOMENT_ID_SQL = "SELECT * FROM `comment` WHERE moment_id = ? AND deleted = 0 ORDER BY create_time ASC LIMIT ? OFFSET ?";

    private static final String SELECT_BY_USER_ID_SQL = "SELECT * FROM `comment` WHERE user_id = ? AND deleted = 0 ORDER BY create_time DESC LIMIT ? OFFSET ?";

    private static final String SELECT_BY_PARENT_ID_SQL = "SELECT * FROM `comment` WHERE parent_id = ? AND deleted = 0 ORDER BY create_time ASC";

    private static final String COUNT_BY_MOMENT_ID_SQL = "SELECT COUNT(*) FROM `comment` WHERE moment_id = ? AND deleted = 0";

    private static final String COUNT_BY_PARENT_ID_SQL = "SELECT COUNT(*) FROM `comment` WHERE parent_id = ? AND deleted = 0";

    /**
     * 插入评论记录
     * @param conn 数据库连接
     * @param comment 评论对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int insert(Connection conn, Comment comment) throws SQLException {
        try {
            logger.debug("开始插入评论记录 - userId: {}, momentId: {}", comment.getUserId(), comment.getMomentId());
            setBaseEntityProperties(comment, true);
            
            int result = update(conn, INSERT_SQL,
                    comment.getUserId(), comment.getMomentId(), comment.getContent(), comment.getParentId(),
                    comment.getCreateTime(), comment.getUpdateTime(), comment.getDeleted(), comment.getVersion());
            
            logger.debug("插入评论记录成功 - id: {}", comment.getId());
            return result;
        } catch (SQLException e) {
            logger.error("插入评论记录失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据ID删除评论
     * @param conn 数据库连接
     * @param id 评论ID
     * @return 删除的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int deleteById(Connection conn, Long id) throws SQLException {
        try {
            logger.debug("开始删除评论 - id: {}", id);
            int result = update(conn, DELETE_SQL, id);
            logger.debug("删除评论成功 - id: {}", id);
            return result;
        } catch (SQLException e) {
            logger.error("删除评论失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 更新评论记录
     * @param conn 数据库连接
     * @param comment 评论对象
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int update(Connection conn, Comment comment) throws SQLException {
        try {
            logger.debug("开始更新评论记录 - id: {}", comment.getId());
            setBaseEntityProperties(comment, false);
            
            int result = update(conn, UPDATE_SQL,
                    comment.getContent(), comment.getParentId(),
                    comment.getUpdateTime(), comment.getId(), comment.getVersion());
            
            logger.debug("更新评论记录成功 - id: {}", comment.getId());
            return result;
        } catch (SQLException e) {
            logger.error("更新评论记录失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据ID查询评论
     * @param conn 数据库连接
     * @param id 评论ID
     * @return 评论对象
     * @throws SQLException SQLException
     */
    @Override
    public Comment selectById(Connection conn, Long id) throws SQLException {
        try {
            logger.debug("根据ID查询评论 - id: {}", id);
            return queryForObject(conn, SELECT_BY_ID_SQL, id);
        } catch (SQLException e) {
            logger.error("根据ID查询评论失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 查询所有评论
     * @param conn 数据库连接
     * @return 评论列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Comment> selectAll(Connection conn) throws SQLException {
        try {
            logger.debug("查询所有评论");
            return query(conn, SELECT_ALL_SQL);
        } catch (SQLException e) {
            logger.error("查询所有评论失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据动态ID查询评论列表（分页）
     * @param conn 数据库连接
     * @param momentId 动态ID
     * @param start 起始位置
     * @param pageSize 每页大小
     * @return 评论列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Comment> selectByMomentId(Connection conn, Long momentId, int start, int pageSize) throws SQLException {
        try {
            logger.debug("根据动态ID查询评论列表 - momentId: {}, start: {}, pageSize: {}", momentId, start, pageSize);
            return query(conn, SELECT_BY_MOMENT_ID_SQL, momentId, pageSize, start);
        } catch (SQLException e) {
            logger.error("根据动态ID查询评论列表失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据用户ID查询评论列表（分页）
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param start 起始位置
     * @param pageSize 每页大小
     * @return 评论列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Comment> selectByUserId(Connection conn, Long userId, int start, int pageSize) throws SQLException {
        try {
            logger.debug("根据用户ID查询评论列表 - userId: {}, start: {}, pageSize: {}", userId, start, pageSize);
            return query(conn, SELECT_BY_USER_ID_SQL, userId, pageSize, start);
        } catch (SQLException e) {
            logger.error("根据用户ID查询评论列表失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据父评论ID查询回复列表
     * @param conn 数据库连接
     * @param parentId 父评论ID
     * @return 回复列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Comment> selectByParentId(Connection conn, Long parentId) throws SQLException {
        try {
            logger.debug("根据父评论ID查询回复列表 - parentId: {}", parentId);
            return query(conn, SELECT_BY_PARENT_ID_SQL, parentId);
        } catch (SQLException e) {
            logger.error("根据父评论ID查询回复列表失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据动态ID统计评论数
     * @param conn 数据库连接
     * @param momentId 动态ID
     * @return 评论数
     * @throws SQLException SQLException
     */
    @Override
    public long countByMomentId(Connection conn, Long momentId) throws SQLException {
        try {
            logger.debug("根据动态ID统计评论数 - momentId: {}", momentId);
            return getCount(conn, COUNT_BY_MOMENT_ID_SQL, momentId);
        } catch (SQLException e) {
            logger.error("根据动态ID统计评论数失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据父评论ID统计回复数
     * @param conn 数据库连接
     * @param parentId 父评论ID
     * @return 回复数
     * @throws SQLException SQLException
     */
    @Override
    public long countByParentId(Connection conn, Long parentId) throws SQLException {
        try {
            logger.debug("根据父评论ID统计回复数 - parentId: {}", parentId);
            return getCount(conn, COUNT_BY_PARENT_ID_SQL, parentId);
        } catch (SQLException e) {
            logger.error("根据父评论ID统计回复数失败: " + e.getMessage(), e);
            throw e;
        }
    }
}
