package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.ActivityDAO;
import com.smartcommunity.model.Activity;
import com.smartcommunity.model.BaseEntity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 活动DAO实现类
 */
public class ActivityDAOImpl extends BaseDAOImpl<Activity> implements ActivityDAO {
    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO activity (title, start_time, end_time, location, description, " +
            "max_participants, current_participants, status, creator_type, create_time, update_time, creator_id, updater_id, deleted, version) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_SQL = "UPDATE activity SET title = ?, start_time = ?, end_time = ?, location = ?, " +
            "description = ?, max_participants = ?, current_participants = ?, status = ?, creator_type = ?, " +
            "update_time = ?, updater_id = ? WHERE id = ?";
    
    private static final String DELETE_SQL = "DELETE FROM activity WHERE id = ?";
    
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM activity WHERE id = ?";
    
    private static final String SELECT_ALL_SQL = "SELECT * FROM activity ORDER BY create_time DESC";
    
    private static final String SELECT_BY_STATUS_SQL = "SELECT * FROM activity WHERE (? IS NULL OR status = ?) " +
            "ORDER BY create_time DESC " +
            "LIMIT ? OFFSET ?";
    
    private static final String SELECT_BY_CREATOR_ID_SQL = "SELECT * FROM activity WHERE creator_id = ? AND creator_type = ? " +
            "ORDER BY create_time DESC " +
            "LIMIT ? OFFSET ?";
    
    private static final String UPDATE_STATUS_SQL = "UPDATE activity SET status = ?, update_time = ?, updater_id = ? WHERE id = ?";
    
    private static final String UPDATE_CURRENT_PARTICIPANTS_SQL = "UPDATE activity SET current_participants = ?, update_time = ? WHERE id = ?";
    
    private static final String COUNT_BY_STATUS_SQL = "SELECT COUNT(*) FROM activity WHERE (? IS NULL OR status = ?)";
    
    private static final String COUNT_BY_CREATOR_ID_SQL = "SELECT COUNT(*) FROM activity WHERE creator_id = ? AND creator_type = ?";

    /**
     * 插入数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int insert(Connection conn, Activity entity) throws SQLException {
        setBaseEntityProperties(entity, true);
        return updateWithGeneratedKeys(conn, INSERT_SQL, entity, 
                entity.getTitle(), entity.getStartTime(), entity.getEndTime(), entity.getLocation(), entity.getDescription(),
                entity.getMaxParticipants(), entity.getCurrentParticipants(), entity.getStatus(), entity.getCreatorType(),
                entity.getCreateTime(), entity.getUpdateTime(), entity.getCreatorId(), entity.getUpdaterId(),
                entity.getDeleted(), entity.getVersion());
    }

    /**
     * 更新数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int update(Connection conn, Activity entity) throws SQLException {
        setBaseEntityProperties(entity, false);
        return update(conn, UPDATE_SQL, 
                entity.getTitle(), entity.getStartTime(), entity.getEndTime(), entity.getLocation(), entity.getDescription(),
                entity.getMaxParticipants(), entity.getCurrentParticipants(), entity.getStatus(), entity.getCreatorType(),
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
    public Activity selectById(Connection conn, Long id) throws SQLException {
        return queryForObject(conn, SELECT_BY_ID_SQL, id);
    }

    /**
     * 查询所有数据
     * @param conn 数据库连接
     * @return 实体对象列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Activity> selectAll(Connection conn) throws SQLException {
        return query(conn, SELECT_ALL_SQL);
    }

    /**
     * 根据状态查询活动列表
     * @param conn 数据库连接
     * @param status 活动状态（可为null）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 活动列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Activity> selectByStatus(Connection conn, Integer status, Integer limit, Integer offset) throws SQLException {
        return query(conn, SELECT_BY_STATUS_SQL, status, status, limit, offset);
    }

    /**
     * 根据创建者ID查询活动列表
     * @param conn 数据库连接
     * @param creatorId 创建者ID
     * @param creatorType 创建者类型
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 活动列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Activity> selectByCreatorId(Connection conn, Long creatorId, Integer creatorType, Integer limit, Integer offset) throws SQLException {
        return query(conn, SELECT_BY_CREATOR_ID_SQL, creatorId, creatorType, limit, offset);
    }

    /**
     * 更新活动状态
     * @param conn 数据库连接
     * @param id 活动ID
     * @param status 活动状态
     * @param updaterId 更新者ID
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int updateStatus(Connection conn, Long id, Integer status, Long updaterId) throws SQLException {
        return update(conn, UPDATE_STATUS_SQL, status, new Date(), updaterId, id);
    }

    /**
     * 更新当前报名人数
     * @param conn 数据库连接
     * @param id 活动ID
     * @param currentParticipants 当前报名人数
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int updateCurrentParticipants(Connection conn, Long id, Integer currentParticipants) throws SQLException {
        return update(conn, UPDATE_CURRENT_PARTICIPANTS_SQL, currentParticipants, new Date(), id);
    }

    /**
     * 根据状态统计活动数量
     * @param conn 数据库连接
     * @param status 活动状态（可为null）
     * @return 活动数量
     * @throws SQLException SQLException
     */
    @Override
    public long countByStatus(Connection conn, Integer status) throws SQLException {
        return getCount(conn, COUNT_BY_STATUS_SQL, status, status);
    }

    /**
     * 根据创建者ID统计活动数量
     * @param conn 数据库连接
     * @param creatorId 创建者ID
     * @param creatorType 创建者类型
     * @return 活动数量
     * @throws SQLException SQLException
     */
    @Override
    public long countByCreatorId(Connection conn, Long creatorId, Integer creatorType) throws SQLException {
        return getCount(conn, COUNT_BY_CREATOR_ID_SQL, creatorId, creatorType);
    }

    /**
     * 设置基础实体属性
     * @param entity 实体对象
     * @param isInsert 是否为插入操作
     */
    protected void setBaseEntityProperties(Activity entity, boolean isInsert) {
        Date now = new Date();
        if (isInsert) {
            entity.setCreateTime(now);
            entity.setUpdateTime(now);
            entity.setDeleted(0);
            entity.setVersion(1);
            if (entity.getCurrentParticipants() == null) {
                entity.setCurrentParticipants(0);
            }
        } else {
            entity.setUpdateTime(now);
        }
    }
}