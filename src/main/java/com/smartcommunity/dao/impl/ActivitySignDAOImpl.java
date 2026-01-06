package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.ActivitySignDAO;
import com.smartcommunity.model.ActivitySign;
import com.smartcommunity.model.BaseEntity;
import com.smartcommunity.utils.DBUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 活动报名记录DAO实现类
 */
public class ActivitySignDAOImpl extends BaseDAOImpl<ActivitySign> implements ActivitySignDAO {
    private static final Logger logger = LogManager.getLogger(ActivitySignDAOImpl.class);

    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO activity_sign (activity_id, user_id, sign_status, " +
            "create_time, update_time, creator_id, updater_id, deleted, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_SQL = "UPDATE activity_sign SET activity_id = ?, user_id = ?, sign_status = ?, " +
            "update_time = ?, updater_id = ? WHERE id = ? AND version = ?";
    private static final String DELETE_SQL = "DELETE FROM activity_sign WHERE id = ?";
    private static final String SELECT_BY_ID_SQL = "SELECT id, activity_id, user_id, sign_status, " +
            "create_time, update_time, creator_id, updater_id, deleted, version " +
            "FROM activity_sign WHERE id = ? AND deleted = 0";
    private static final String SELECT_ALL_SQL = "SELECT id, activity_id, user_id, sign_status, " +
            "create_time, update_time, creator_id, updater_id, deleted, version " +
            "FROM activity_sign WHERE deleted = 0";
    private static final String SELECT_BY_ACTIVITY_ID_SQL = "SELECT id, activity_id, user_id, sign_status, " +
            "checkin_time, create_time, update_time, creator_id, updater_id, deleted, version " +
            "FROM activity_sign WHERE activity_id = ? AND deleted = 0";
    private static final String SELECT_BY_ACTIVITY_ID_WITH_STATUS_SQL = "SELECT id, activity_id, user_id, sign_status, " +
            "checkin_time, create_time, update_time, creator_id, updater_id, deleted, version " +
            "FROM activity_sign WHERE activity_id = ? AND deleted = 0" +
            " AND (? IS NULL OR sign_status = ?) ORDER BY create_time DESC LIMIT ? OFFSET ?";
    private static final String SELECT_BY_USER_ID_SQL = "SELECT id, activity_id, user_id, sign_status, " +
            "checkin_time, create_time, update_time, creator_id, updater_id, deleted, version " +
            "FROM activity_sign WHERE user_id = ? AND deleted = 0";
    private static final String SELECT_BY_USER_ID_WITH_STATUS_SQL = "SELECT id, activity_id, user_id, sign_status, " +
            "checkin_time, create_time, update_time, creator_id, updater_id, deleted, version " +
            "FROM activity_sign WHERE user_id = ? AND deleted = 0" +
            " AND (? IS NULL OR sign_status = ?) ORDER BY create_time DESC LIMIT ? OFFSET ?";
    private static final String SELECT_BY_ACTIVITY_ID_AND_USER_ID_SQL = "SELECT id, activity_id, user_id, sign_status, " +
            "checkin_time, create_time, update_time, creator_id, updater_id, deleted, version " +
            "FROM activity_sign WHERE activity_id = ? AND user_id = ? AND deleted = 0";
    private static final String UPDATE_SIGN_STATUS_SQL = "UPDATE activity_sign SET sign_status = ?, " +
            "update_time = ?, updater_id = ? WHERE id = ?";
    private static final String COUNT_BY_ACTIVITY_ID_SQL = "SELECT COUNT(*) FROM activity_sign " +
            "WHERE activity_id = ? AND deleted = 0";
    private static final String COUNT_BY_ACTIVITY_ID_WITH_STATUS_SQL = "SELECT COUNT(*) FROM activity_sign " +
            "WHERE activity_id = ? AND deleted = 0 AND (? IS NULL OR sign_status = ?)";
    private static final String COUNT_BY_USER_ID_WITH_STATUS_SQL = "SELECT COUNT(*) FROM activity_sign " +
            "WHERE user_id = ? AND deleted = 0 AND (? IS NULL OR sign_status = ?)";
    private static final String UPDATE_CHECKIN_TIME_SQL = "UPDATE activity_sign SET checkin_time = ?, " +
            "update_time = ? WHERE activity_id = ? AND user_id = ? AND deleted = 0";
    private static final String SELECT_CHECKED_IN_BY_ACTIVITY_ID_SQL = "SELECT id, activity_id, user_id, sign_status, " +
            "checkin_time, create_time, update_time, creator_id, updater_id, deleted, version " +
            "FROM activity_sign WHERE activity_id = ? AND checkin_time IS NOT NULL AND deleted = 0 ORDER BY checkin_time DESC";
    private static final String UPDATE_STATUS_SQL = "UPDATE activity_sign SET sign_status = ?, update_time = ?, " +
            "updater_id = ? WHERE id = ? AND version = ?";

    /**
     * 插入数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int insert(Connection conn, ActivitySign entity) throws SQLException {
        setBaseEntityProperties(entity, true);
        logger.debug("插入报名记录: activityId={}, userId={}, status={}", entity.getActivityId(), entity.getUserId(), entity.getStatus());
        int result = update(conn, INSERT_SQL, 
                entity.getActivityId(), entity.getUserId(), entity.getStatus(),
                entity.getCreateTime(), entity.getUpdateTime(), entity.getCreatorId(), entity.getUpdaterId(),
                entity.getDeleted(), entity.getVersion());
        logger.debug("插入报名记录结果: {}", result);
        return result;
    }

    /**
     * 更新数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int update(Connection conn, ActivitySign entity) throws SQLException {
        setBaseEntityProperties(entity, false);
        return update(conn, UPDATE_SQL, 
                entity.getActivityId(), entity.getUserId(), entity.getStatus(),
                entity.getUpdateTime(), entity.getUpdaterId(), entity.getId(), entity.getVersion());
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
    public ActivitySign selectById(Connection conn, Long id) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(SELECT_BY_ID_SQL);
            ps.setLong(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToEntity(rs);
            }
            return null;
        } finally {
            closeResource(null, ps, rs);
        }
    }

    /**
     * 查询所有数据
     * @param conn 数据库连接
     * @return 实体对象列表
     * @throws SQLException SQLException
     */
    @Override
    public List<ActivitySign> selectAll(Connection conn) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<ActivitySign> list = new ArrayList<>();
        try {
            ps = conn.prepareStatement(SELECT_ALL_SQL);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToEntity(rs));
            }
            return list;
        } finally {
            closeResource(null, ps, rs);
        }
    }

    /**
     * 根据活动ID查询报名记录
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @return 报名记录列表
     * @throws SQLException SQLException
     */
    @Override
    public List<ActivitySign> selectByActivityId(Connection conn, Long activityId, Integer status, Integer limit, Integer offset) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<ActivitySign> list = new ArrayList<>();
        try {
            ps = conn.prepareStatement(SELECT_BY_ACTIVITY_ID_WITH_STATUS_SQL);
            ps.setLong(1, activityId);
            ps.setObject(2, status);
            ps.setObject(3, status);
            ps.setInt(4, limit);
            ps.setInt(5, offset);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToEntity(rs));
            }
            return list;
        } finally {
            closeResource(null, ps, rs);
        }
    }
    
    public List<ActivitySign> selectByActivityId(Connection conn, Long activityId) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<ActivitySign> list = new ArrayList<>();
        try {
            ps = conn.prepareStatement(SELECT_BY_ACTIVITY_ID_SQL);
            ps.setLong(1, activityId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToEntity(rs));
            }
            return list;
        } finally {
            closeResource(null, ps, rs);
        }
    }

    /**
     * 根据用户ID查询报名记录
     * @param conn 数据库连接
     * @param userId 用户ID
     * @return 报名记录列表
     * @throws SQLException SQLException
     */
    @Override
    public List<ActivitySign> selectByUserId(Connection conn, Long userId, Integer status, Integer limit, Integer offset) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<ActivitySign> list = new ArrayList<>();
        try {
            ps = conn.prepareStatement(SELECT_BY_USER_ID_WITH_STATUS_SQL);
            ps.setLong(1, userId);
            ps.setObject(2, status);
            ps.setObject(3, status);
            ps.setInt(4, limit);
            ps.setInt(5, offset);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToEntity(rs));
            }
            return list;
        } finally {
            closeResource(null, ps, rs);
        }
    }
    
    public List<ActivitySign> selectByUserId(Connection conn, Long userId) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<ActivitySign> list = new ArrayList<>();
        try {
            ps = conn.prepareStatement(SELECT_BY_USER_ID_SQL);
            ps.setLong(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToEntity(rs));
            }
            return list;
        } finally {
            closeResource(null, ps, rs);
        }
    }

    /**
     * 根据活动ID和用户ID查询报名记录
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 报名记录
     * @throws SQLException SQLException
     */
    @Override
    public ActivitySign selectByActivityIdAndUserId(Connection conn, Long activityId, Long userId) throws SQLException {
        logger.debug("查询报名记录: activityId={}, userId={}", activityId, userId);
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(SELECT_BY_ACTIVITY_ID_AND_USER_ID_SQL);
            ps.setLong(1, activityId);
            ps.setLong(2, userId);
            rs = ps.executeQuery();
            if (rs.next()) {
                ActivitySign result = mapResultSetToEntity(rs);
                logger.debug("查询报名记录结果: {}", result);
                return result;
            }
            return null;
        } finally {
            closeResource(null, ps, rs);
        }
    }

    /**
     * 根据活动ID统计报名人数
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @return 报名人数
     * @throws SQLException SQLException
     */
    @Override
    public long countByActivityId(Connection conn, Long activityId, Integer status) throws SQLException {
        return getCount(conn, COUNT_BY_ACTIVITY_ID_WITH_STATUS_SQL, activityId, status, status);
    }
    
    public long countByActivityId(Connection conn, Long activityId) throws SQLException {
        return getCount(conn, COUNT_BY_ACTIVITY_ID_SQL, activityId);
    }
    
    @Override
    public int updateSignStatus(Connection conn, Long id, Integer status, Long updaterId) throws SQLException {
        // 先查询当前版本号
        ActivitySign activitySign = selectById(conn, id);
        if (activitySign == null) {
            return 0;
        }
        return update(conn, UPDATE_STATUS_SQL, status, new java.util.Date(), updaterId, id, activitySign.getVersion());
    }
    
    @Override
    public long countByUserId(Connection conn, Long userId, Integer status) throws SQLException {
        return getCount(conn, COUNT_BY_USER_ID_WITH_STATUS_SQL, userId, status, status);
    }

    /**
     * 更新报名状态（带版本号）
     * @param conn 数据库连接
     * @param id 报名记录ID
     * @param status 新状态
     * @param updaterId 更新人ID
     * @param version 版本号
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    public int updateStatus(Connection conn, Long id, Integer status, Long updaterId, Integer version) throws SQLException {
        return update(conn, UPDATE_STATUS_SQL, status, new java.util.Date(), updaterId, id, version);
    }

    /**
     * 将ResultSet映射为ActivitySign实体
     * @param rs ResultSet对象
     * @return ActivitySign实体
     * @throws SQLException SQLException
     */
    protected ActivitySign mapResultSetToEntity(ResultSet rs) throws SQLException {
        ActivitySign activitySign = new ActivitySign();
        activitySign.setId(rs.getLong("id"));
        activitySign.setActivityId(rs.getLong("activity_id"));
        activitySign.setUserId(rs.getLong("user_id"));
        activitySign.setStatus(rs.getInt("sign_status"));
        activitySign.setCheckinTime(rs.getTimestamp("checkin_time"));
        activitySign.setCreateTime(rs.getTimestamp("create_time"));
        activitySign.setUpdateTime(rs.getTimestamp("update_time"));
        activitySign.setCreatorId(rs.getLong("creator_id"));
        activitySign.setUpdaterId(rs.getLong("updater_id"));
        activitySign.setDeleted(rs.getInt("deleted"));
        activitySign.setVersion(rs.getInt("version"));
        return activitySign;
    }

    /**
     * 设置基础实体属性
     * @param entity 实体对象
     * @param isInsert 是否为插入操作
     */
    protected void setBaseEntityProperties(ActivitySign entity, boolean isInsert) {
        java.util.Date now = new java.util.Date();
        if (isInsert) {
            entity.setCreateTime(now);
            entity.setUpdateTime(now);
            entity.setDeleted(0);
            entity.setVersion(1);
            if (entity.getStatus() == null) {
                entity.setStatus(ActivitySign.STATUS_PENDING);
            }
        } else {
            entity.setUpdateTime(now);
        }
    }

    @Override
    public int updateCheckinTime(Connection conn, Long activityId, Long userId, Date checkinTime) throws SQLException {
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(UPDATE_CHECKIN_TIME_SQL);
            ps.setTimestamp(1, new java.sql.Timestamp(checkinTime.getTime()));
            ps.setTimestamp(2, new java.sql.Timestamp(new java.util.Date().getTime()));
            ps.setLong(3, activityId);
            ps.setLong(4, userId);
            return ps.executeUpdate();
        } finally {
            closeResource(null, ps, null);
        }
    }

    @Override
    public List<ActivitySign> selectCheckedInByActivityId(Connection conn, Long activityId) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<ActivitySign> list = new ArrayList<>();
        try {
            ps = conn.prepareStatement(SELECT_CHECKED_IN_BY_ACTIVITY_ID_SQL);
            ps.setLong(1, activityId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToEntity(rs));
            }
            return list;
        } finally {
            closeResource(null, ps, rs);
        }
    }
}
