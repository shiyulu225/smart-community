package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.ActivityReviewDAO;
import com.smartcommunity.model.ActivityReview;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 活动评价DAO实现类
 */
public class ActivityReviewDAOImpl extends BaseDAOImpl<ActivityReview> implements ActivityReviewDAO {
    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO activity_review (activity_id, user_id, rating, comment, " +
            "create_time, update_time, creator_id, updater_id) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_SQL = "UPDATE activity_review SET activity_id = ?, user_id = ?, rating = ?, comment = ?, " +
            "update_time = ?, updater_id = ? WHERE id = ?";
    
    private static final String DELETE_SQL = "DELETE FROM activity_review WHERE id = ?";
    
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM activity_review WHERE id = ?";
    
    private static final String SELECT_ALL_SQL = "SELECT * FROM activity_review ORDER BY create_time DESC";
    
    private static final String SELECT_BY_ACTIVITY_ID_SQL = "SELECT * FROM activity_review WHERE activity_id = ? " +
            "ORDER BY create_time DESC " +
            "LIMIT ? OFFSET ?";
    
    private static final String SELECT_BY_USER_ID_SQL = "SELECT * FROM activity_review WHERE user_id = ? " +
            "ORDER BY create_time DESC " +
            "LIMIT ? OFFSET ?";
    
    private static final String SELECT_BY_ACTIVITY_ID_AND_USER_ID_SQL = "SELECT * FROM activity_review WHERE activity_id = ? AND user_id = ?";
    
    private static final String COUNT_BY_ACTIVITY_ID_SQL = "SELECT COUNT(*) FROM activity_review WHERE activity_id = ?";
    
    private static final String GET_AVERAGE_RATING_SQL = "SELECT AVG(rating) FROM activity_review WHERE activity_id = ?";

    /**
     * 插入数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int insert(Connection conn, ActivityReview entity) throws SQLException {
        setBaseEntityProperties(entity, true);
        return update(conn, INSERT_SQL, 
                entity.getActivityId(), entity.getUserId(), entity.getRating(), entity.getComment(),
                entity.getCreateTime(), entity.getUpdateTime(), entity.getCreatorId(), entity.getUpdaterId());
    }

    /**
     * 更新数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int update(Connection conn, ActivityReview entity) throws SQLException {
        setBaseEntityProperties(entity, false);
        return update(conn, UPDATE_SQL, 
                entity.getActivityId(), entity.getUserId(), entity.getRating(), entity.getComment(),
                entity.getUpdateTime(), entity.getUpdaterId(), entity.getId());
    }

    /**
     * 根据ID删除数据
     * @param conn 数据库连接
     * @param id 主键ID
     * @return 删除的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int deleteById(Connection conn, Long id) throws SQLException {
        return update(conn, DELETE_SQL, id);
    }

    /**
     * 根据ID查询数据
     * @param conn 数据库连接
     * @param id 主键ID
     * @return 实体对象
     * @throws SQLException SQLException
     */
    @Override
    public ActivityReview selectById(Connection conn, Long id) throws SQLException {
        return queryForObject(conn, SELECT_BY_ID_SQL, id);
    }

    /**
     * 查询所有数据
     * @param conn 数据库连接
     * @return 实体对象列表
     * @throws SQLException SQLException
     */
    @Override
    public List<ActivityReview> selectAll(Connection conn) throws SQLException {
        return query(conn, SELECT_ALL_SQL);
    }

    /**
     * 根据活动ID查询评价列表
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 评价列表
     * @throws SQLException SQLException
     */
    @Override
    public List<ActivityReview> selectByActivityId(Connection conn, Long activityId, Integer limit, Integer offset) throws SQLException {
        return query(conn, SELECT_BY_ACTIVITY_ID_SQL, activityId, limit, offset);
    }

    /**
     * 根据用户ID查询评价列表
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 评价列表
     * @throws SQLException SQLException
     */
    @Override
    public List<ActivityReview> selectByUserId(Connection conn, Long userId, Integer limit, Integer offset) throws SQLException {
        return query(conn, SELECT_BY_USER_ID_SQL, userId, limit, offset);
    }

    /**
     * 根据活动ID和用户ID查询评价记录
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 评价记录
     * @throws SQLException SQLException
     */
    @Override
    public ActivityReview selectByActivityIdAndUserId(Connection conn, Long activityId, Long userId) throws SQLException {
        return queryForObject(conn, SELECT_BY_ACTIVITY_ID_AND_USER_ID_SQL, activityId, userId);
    }

    /**
     * 根据活动ID统计评价数量
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @return 评价数量
     * @throws SQLException SQLException
     */
    @Override
    public long countByActivityId(Connection conn, Long activityId) throws SQLException {
        return getCount(conn, COUNT_BY_ACTIVITY_ID_SQL, activityId);
    }

    /**
     * 根据活动ID计算平均评分
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @return 平均评分
     * @throws SQLException SQLException
     */
    @Override
    public double getAverageRatingByActivityId(Connection conn, Long activityId) throws SQLException {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            connection = conn;
            ps = connection.prepareStatement(GET_AVERAGE_RATING_SQL);
            ps.setLong(1, activityId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
            return 0.0;
        } finally {
            closeResource(null, ps, rs);
        }
    }

    /**
     * 设置基础实体属性
     * @param entity 实体对象
     * @param isInsert 是否为插入操作
     */
    protected void setBaseEntityProperties(ActivityReview entity, boolean isInsert) {
        Date now = new Date();
        if (isInsert) {
            entity.setCreateTime(now);
            entity.setUpdateTime(now);
            entity.setDeleted(0);
            entity.setVersion(1);
        } else {
            entity.setUpdateTime(now);
        }
    }
}