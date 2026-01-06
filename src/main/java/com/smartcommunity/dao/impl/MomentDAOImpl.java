package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.MomentDAO;
import com.smartcommunity.model.Moment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 邻里圈动态DAO实现类
 */
public class MomentDAOImpl extends BaseDAOImpl<Moment> implements MomentDAO {
    private static final Logger logger = LogManager.getLogger(MomentDAOImpl.class);

    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO `moment` (user_id, content, images, like_count, comment_count, " +
            "create_time, update_time, deleted, version) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String DELETE_SQL = "DELETE FROM `moment` WHERE id = ?";

    private static final String UPDATE_SQL = "UPDATE `moment` SET content = ?, images = ?, like_count = ?, comment_count = ?, " +
            "update_time = ?, version = version + 1 WHERE id = ? AND version = ?";

    private static final String SELECT_BY_ID_SQL = "SELECT * FROM `moment` WHERE id = ? AND deleted = 0";

    private static final String SELECT_ALL_SQL = "SELECT * FROM `moment` WHERE deleted = 0 ORDER BY create_time DESC";

    private static final String SELECT_BY_PAGE_SQL = "SELECT * FROM `moment` WHERE deleted = 0 ORDER BY create_time DESC LIMIT ? OFFSET ?";

    private static final String SELECT_BY_USER_ID_SQL = "SELECT * FROM `moment` WHERE user_id = ? AND deleted = 0 ORDER BY create_time DESC LIMIT ? OFFSET ?";

    private static final String UPDATE_LIKE_COUNT_INC_SQL = "UPDATE `moment` SET like_count = like_count + 1 WHERE id = ? AND deleted = 0";

    private static final String UPDATE_LIKE_COUNT_DEC_SQL = "UPDATE `moment` SET like_count = like_count - 1 WHERE id = ? AND deleted = 0 AND like_count > 0";

    private static final String UPDATE_COMMENT_COUNT_INC_SQL = "UPDATE `moment` SET comment_count = comment_count + 1 WHERE id = ? AND deleted = 0";

    private static final String UPDATE_COMMENT_COUNT_DEC_SQL = "UPDATE `moment` SET comment_count = comment_count - 1 WHERE id = ? AND deleted = 0 AND comment_count > 0";

    /**
     * 插入动态数据
     * @param conn 数据库连接
     * @param moment 动态对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int insert(Connection conn, Moment moment) throws SQLException {
        try {
            logger.debug("开始插入动态数据 - userId: {}", moment.getUserId());
            setBaseEntityProperties(moment, true);
            
            if (moment.getLikeCount() == null) {
                moment.setLikeCount(0);
            }
            if (moment.getCommentCount() == null) {
                moment.setCommentCount(0);
            }
            
            int result = updateWithGeneratedKeys(conn, INSERT_SQL, moment,
                    moment.getUserId(), moment.getContent(), moment.getImages(), moment.getLikeCount(), moment.getCommentCount(),
                    moment.getCreateTime(), moment.getUpdateTime(), moment.getDeleted(), moment.getVersion());
            
            logger.debug("插入动态数据成功 - id: {}", moment.getId());
            return result;
        } catch (SQLException e) {
            logger.error("插入动态数据失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据ID删除动态
     * @param conn 数据库连接
     * @param id 动态ID
     * @return 删除的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int deleteById(Connection conn, Long id) throws SQLException {
        try {
            logger.debug("开始删除动态数据 - id: {}", id);
            int result = update(conn, DELETE_SQL, id);
            logger.debug("删除动态数据成功 - id: {}", id);
            return result;
        } catch (SQLException e) {
            logger.error("删除动态数据失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 更新动态数据
     * @param conn 数据库连接
     * @param moment 动态对象
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int update(Connection conn, Moment moment) throws SQLException {
        try {
            logger.debug("开始更新动态数据 - id: {}", moment.getId());
            setBaseEntityProperties(moment, false);
            
            int result = update(conn, UPDATE_SQL,
                    moment.getContent(), moment.getImages(), moment.getLikeCount(), moment.getCommentCount(),
                    moment.getUpdateTime(), moment.getId(), moment.getVersion());
            
            logger.debug("更新动态数据成功 - id: {}", moment.getId());
            return result;
        } catch (SQLException e) {
            logger.error("更新动态数据失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据ID查询动态
     * @param conn 数据库连接
     * @param id 动态ID
     * @return 动态对象
     * @throws SQLException SQLException
     */
    @Override
    public Moment selectById(Connection conn, Long id) throws SQLException {
        try {
            logger.debug("根据ID查询动态 - id: {}", id);
            return queryForObject(conn, SELECT_BY_ID_SQL, id);
        } catch (SQLException e) {
            logger.error("根据ID查询动态失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 查询所有动态
     * @param conn 数据库连接
     * @return 动态列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Moment> selectAll(Connection conn) throws SQLException {
        try {
            logger.debug("查询所有动态");
            return query(conn, SELECT_ALL_SQL);
        } catch (SQLException e) {
            logger.error("查询所有动态失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 分页查询动态列表
     * @param conn 数据库连接
     * @param start 起始位置
     * @param pageSize 每页大小
     * @return 动态列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Moment> selectByPage(Connection conn, int start, int pageSize) throws SQLException {
        try {
            logger.debug("分页查询动态列表 - start: {}, pageSize: {}", start, pageSize);
            return query(conn, SELECT_BY_PAGE_SQL, pageSize, start);
        } catch (SQLException e) {
            logger.error("分页查询动态列表失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据用户ID查询动态列表
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param start 起始位置
     * @param pageSize 每页大小
     * @return 动态列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Moment> selectByUserId(Connection conn, Long userId, int start, int pageSize) throws SQLException {
        try {
            logger.debug("根据用户ID查询动态列表 - userId: {}, start: {}, pageSize: {}", userId, start, pageSize);
            return query(conn, SELECT_BY_USER_ID_SQL, userId, pageSize, start);
        } catch (SQLException e) {
            logger.error("根据用户ID查询动态列表失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 更新动态的点赞数
     * @param conn 数据库连接
     * @param id 动态ID
     * @param increment 是否增加（true为增加，false为减少）
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int updateLikeCount(Connection conn, Long id, boolean increment) throws SQLException {
        try {
            logger.debug("更新动态点赞数 - id: {}, increment: {}", id, increment);
            String sql = increment ? UPDATE_LIKE_COUNT_INC_SQL : UPDATE_LIKE_COUNT_DEC_SQL;
            int result = update(conn, sql, id);
            logger.debug("更新动态点赞数成功 - id: {}", id);
            return result;
        } catch (SQLException e) {
            logger.error("更新动态点赞数失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 更新动态的评论数
     * @param conn 数据库连接
     * @param id 动态ID
     * @param increment 是否增加（true为增加，false为减少）
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int updateCommentCount(Connection conn, Long id, boolean increment) throws SQLException {
        try {
            logger.debug("更新动态评论数 - id: {}, increment: {}", id, increment);
            String sql = increment ? UPDATE_COMMENT_COUNT_INC_SQL : UPDATE_COMMENT_COUNT_DEC_SQL;
            int result = update(conn, sql, id);
            logger.debug("更新动态评论数成功 - id: {}", id);
            return result;
        } catch (SQLException e) {
            logger.error("更新动态评论数失败: " + e.getMessage(), e);
            throw e;
        }
    }
}
