package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.LikeDAO;
import com.smartcommunity.model.Like;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 点赞DAO实现类
 */
public class LikeDAOImpl extends BaseDAOImpl<Like> implements LikeDAO {
    private static final Logger logger = LogManager.getLogger(LikeDAOImpl.class);

    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO `like` (user_id, moment_id, " +
            "create_time, update_time, deleted, version) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String DELETE_SQL = "DELETE FROM `like` WHERE id = ?";

    private static final String UPDATE_SQL = "UPDATE `like` SET " +
            "update_time = ?, version = version + 1 WHERE id = ? AND version = ?";

    private static final String SELECT_BY_ID_SQL = "SELECT * FROM `like` WHERE id = ? AND deleted = 0";

    private static final String SELECT_ALL_SQL = "SELECT * FROM `like` WHERE deleted = 0 ORDER BY create_time DESC";

    private static final String SELECT_BY_USER_ID_AND_MOMENT_ID_SQL = "SELECT * FROM `like` WHERE user_id = ? AND moment_id = ? AND deleted = 0";

    private static final String SELECT_BY_MOMENT_ID_SQL = "SELECT * FROM `like` WHERE moment_id = ? AND deleted = 0 ORDER BY create_time DESC";

    private static final String SELECT_BY_USER_ID_SQL = "SELECT * FROM `like` WHERE user_id = ? AND deleted = 0 ORDER BY create_time DESC";

    private static final String COUNT_BY_MOMENT_ID_SQL = "SELECT COUNT(*) FROM `like` WHERE moment_id = ? AND deleted = 0";

    private static final String DELETE_BY_USER_ID_AND_MOMENT_ID_SQL = "DELETE FROM `like` WHERE user_id = ? AND moment_id = ? AND deleted = 0";

    /**
     * 插入点赞记录
     * @param conn 数据库连接
     * @param like 点赞对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int insert(Connection conn, Like like) throws SQLException {
        try {
            logger.debug("开始插入点赞记录 - userId: {}, momentId: {}", like.getUserId(), like.getMomentId());
            setBaseEntityProperties(like, true);
            
            int result = update(conn, INSERT_SQL,
                    like.getUserId(), like.getMomentId(),
                    like.getCreateTime(), like.getUpdateTime(), like.getDeleted(), like.getVersion());
            
            logger.debug("插入点赞记录成功 - id: {}", like.getId());
            return result;
        } catch (SQLException e) {
            logger.error("插入点赞记录失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据ID删除点赞记录
     * @param conn 数据库连接
     * @param id 点赞ID
     * @return 删除的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int deleteById(Connection conn, Long id) throws SQLException {
        try {
            logger.debug("开始删除点赞记录 - id: {}", id);
            int result = update(conn, DELETE_SQL, id);
            logger.debug("删除点赞记录成功 - id: {}", id);
            return result;
        } catch (SQLException e) {
            logger.error("删除点赞记录失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 更新点赞记录
     * @param conn 数据库连接
     * @param like 点赞对象
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int update(Connection conn, Like like) throws SQLException {
        try {
            logger.debug("开始更新点赞记录 - id: {}", like.getId());
            setBaseEntityProperties(like, false);
            
            int result = update(conn, UPDATE_SQL,
                    like.getUpdateTime(), like.getId(), like.getVersion());
            
            logger.debug("更新点赞记录成功 - id: {}", like.getId());
            return result;
        } catch (SQLException e) {
            logger.error("更新点赞记录失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据ID查询点赞记录
     * @param conn 数据库连接
     * @param id 点赞ID
     * @return 点赞对象
     * @throws SQLException SQLException
     */
    @Override
    public Like selectById(Connection conn, Long id) throws SQLException {
        try {
            logger.debug("根据ID查询点赞记录 - id: {}", id);
            return queryForObject(conn, SELECT_BY_ID_SQL, id);
        } catch (SQLException e) {
            logger.error("根据ID查询点赞记录失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 查询所有点赞记录
     * @param conn 数据库连接
     * @return 点赞记录列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Like> selectAll(Connection conn) throws SQLException {
        try {
            logger.debug("查询所有点赞记录");
            return query(conn, SELECT_ALL_SQL);
        } catch (SQLException e) {
            logger.error("查询所有点赞记录失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据用户ID和动态ID查询点赞记录
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param momentId 动态ID
     * @return 点赞记录
     * @throws SQLException SQLException
     */
    @Override
    public Like selectByUserIdAndMomentId(Connection conn, Long userId, Long momentId) throws SQLException {
        try {
            logger.debug("根据用户ID和动态ID查询点赞记录 - userId: {}, momentId: {}", userId, momentId);
            return queryForObject(conn, SELECT_BY_USER_ID_AND_MOMENT_ID_SQL, userId, momentId);
        } catch (SQLException e) {
            logger.error("根据用户ID和动态ID查询点赞记录失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据动态ID查询点赞记录列表
     * @param conn 数据库连接
     * @param momentId 动态ID
     * @return 点赞记录列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Like> selectByMomentId(Connection conn, Long momentId) throws SQLException {
        try {
            logger.debug("根据动态ID查询点赞记录列表 - momentId: {}", momentId);
            return query(conn, SELECT_BY_MOMENT_ID_SQL, momentId);
        } catch (SQLException e) {
            logger.error("根据动态ID查询点赞记录列表失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据用户ID查询点赞记录列表
     * @param conn 数据库连接
     * @param userId 用户ID
     * @return 点赞记录列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Like> selectByUserId(Connection conn, Long userId) throws SQLException {
        try {
            logger.debug("根据用户ID查询点赞记录列表 - userId: {}", userId);
            return query(conn, SELECT_BY_USER_ID_SQL, userId);
        } catch (SQLException e) {
            logger.error("根据用户ID查询点赞记录列表失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据动态ID统计点赞数
     * @param conn 数据库连接
     * @param momentId 动态ID
     * @return 点赞数
     * @throws SQLException SQLException
     */
    @Override
    public long countByMomentId(Connection conn, Long momentId) throws SQLException {
        try {
            logger.debug("根据动态ID统计点赞数 - momentId: {}", momentId);
            return getCount(conn, COUNT_BY_MOMENT_ID_SQL, momentId);
        } catch (SQLException e) {
            logger.error("根据动态ID统计点赞数失败: " + e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 根据用户ID和动态ID删除点赞记录
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param momentId 动态ID
     * @return 删除的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int deleteByUserIdAndMomentId(Connection conn, Long userId, Long momentId) throws SQLException {
        try {
            logger.debug("根据用户ID和动态ID删除点赞记录 - userId: {}, momentId: {}", userId, momentId);
            return update(conn, DELETE_BY_USER_ID_AND_MOMENT_ID_SQL, userId, momentId);
        } catch (SQLException e) {
            logger.error("根据用户ID和动态ID删除点赞记录失败: " + e.getMessage(), e);
            throw e;
        }
    }
}
