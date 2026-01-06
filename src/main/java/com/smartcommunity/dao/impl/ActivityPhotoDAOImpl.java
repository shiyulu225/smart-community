package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.ActivityPhotoDAO;
import com.smartcommunity.model.ActivityPhoto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 活动照片DAO实现类
 */
public class ActivityPhotoDAOImpl extends BaseDAOImpl<ActivityPhoto> implements ActivityPhotoDAO {
    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO activity_photo (activity_id, photo_url, description, " +
            "create_time, update_time, creator_id, updater_id) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_SQL = "UPDATE activity_photo SET activity_id = ?, photo_url = ?, description = ?, " +
            "update_time = ?, updater_id = ? WHERE id = ?";
    
    private static final String DELETE_SQL = "DELETE FROM activity_photo WHERE id = ?";
    
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM activity_photo WHERE id = ?";
    
    private static final String SELECT_ALL_SQL = "SELECT * FROM activity_photo ORDER BY create_time DESC";
    
    private static final String SELECT_BY_ACTIVITY_ID_SQL = "SELECT * FROM activity_photo WHERE activity_id = ? " +
            "ORDER BY create_time DESC " +
            "LIMIT ? OFFSET ?";
    
    private static final String COUNT_BY_ACTIVITY_ID_SQL = "SELECT COUNT(*) FROM activity_photo WHERE activity_id = ?";

    /**
     * 插入数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int insert(Connection conn, ActivityPhoto entity) throws SQLException {
        setBaseEntityProperties(entity, true);
        return update(conn, INSERT_SQL, 
                entity.getActivityId(), entity.getPhotoUrl(), entity.getDescription(),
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
    public int update(Connection conn, ActivityPhoto entity) throws SQLException {
        setBaseEntityProperties(entity, false);
        return update(conn, UPDATE_SQL, 
                entity.getActivityId(), entity.getPhotoUrl(), entity.getDescription(),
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
    public ActivityPhoto selectById(Connection conn, Long id) throws SQLException {
        return queryForObject(conn, SELECT_BY_ID_SQL, id);
    }

    /**
     * 查询所有数据
     * @param conn 数据库连接
     * @return 实体对象列表
     * @throws SQLException SQLException
     */
    @Override
    public List<ActivityPhoto> selectAll(Connection conn) throws SQLException {
        return query(conn, SELECT_ALL_SQL);
    }

    /**
     * 根据活动ID查询照片列表
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 照片列表
     * @throws SQLException SQLException
     */
    @Override
    public List<ActivityPhoto> selectByActivityId(Connection conn, Long activityId, Integer limit, Integer offset) throws SQLException {
        return query(conn, SELECT_BY_ACTIVITY_ID_SQL, activityId, limit, offset);
    }

    /**
     * 根据活动ID统计照片数量
     * @param conn 数据库连接
     * @param activityId 活动ID
     * @return 照片数量
     * @throws SQLException SQLException
     */
    @Override
    public long countByActivityId(Connection conn, Long activityId) throws SQLException {
        return getCount(conn, COUNT_BY_ACTIVITY_ID_SQL, activityId);
    }

    /**
     * 设置基础实体属性
     * @param entity 实体对象
     * @param isInsert 是否为插入操作
     */
    protected void setBaseEntityProperties(ActivityPhoto entity, boolean isInsert) {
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