package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.RepairDAO;
import com.smartcommunity.model.Repair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 报修DAO实现类
 */
public class RepairDAOImpl extends BaseDAOImpl<Repair> implements RepairDAO {
    private static final Logger logger = LogManager.getLogger(RepairDAOImpl.class);
    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO repair (user_id, category, title, content, address, status, images, assigned_to, " +
            "repair_time, completion_time, remark, create_time, update_time, creator_id, updater_id) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_SQL = "UPDATE repair SET user_id = ?, category = ?, title = ?, content = ?, " +
            "address = ?, status = ?, images = ?, assigned_to = ?, repair_time = ?, completion_time = ?, remark = ?, " +
            "update_time = ?, updater_id = ? WHERE id = ?";
    
    private static final String DELETE_SQL = "DELETE FROM repair WHERE id = ?";
    
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM repair WHERE id = ?";
    
    private static final String SELECT_BY_USER_ID_SQL = "SELECT * FROM repair WHERE user_id = ? " +
            "AND (? IS NULL OR status = ?) " +
            "ORDER BY create_time DESC " +
            "LIMIT ? OFFSET ?";
    
    private static final String SELECT_BY_STATUS_SQL = "SELECT * FROM repair WHERE status = ? " +
            "ORDER BY create_time DESC " +
            "LIMIT ? OFFSET ?";
    
    private static final String COUNT_BY_USER_ID_SQL = "SELECT COUNT(*) FROM repair WHERE user_id = ? " +
            "AND (? IS NULL OR status = ?)";
    
    private static final String COUNT_BY_STATUS_SQL = "SELECT COUNT(*) FROM repair WHERE (? IS NULL OR status = ?)";
    
    private static final String COUNT_ALL_SQL = "SELECT COUNT(*) FROM repair WHERE (? IS NULL OR status = ?)";
    
    private static final String SELECT_ALL_SQL = "SELECT * FROM repair " +
            "WHERE (? IS NULL OR status = ?) " +
            "ORDER BY create_time DESC LIMIT ? OFFSET ?";
    
    private static final String UPDATE_STATUS_SQL = "UPDATE repair SET status = ?, update_time = ?, updater_id = ? WHERE id = ?";
    
    private static final String ASSIGN_TO_SQL = "UPDATE repair SET assigned_to = ?, update_time = ?, updater_id = ? WHERE id = ?";    
    
    private static final String UPDATE_EVALUATION_SQL = "UPDATE repair SET evaluation_content = ?, evaluation_score = ?, update_time = ? WHERE id = ?";    
    
    private static final String SELECT_BY_ASSIGNED_TO_SQL = "SELECT * FROM repair WHERE assigned_to = ? " +
            "AND (? IS NULL OR status = ?) " +
            "ORDER BY create_time DESC " +
            "LIMIT ? OFFSET ?";    
    
    private static final String COUNT_BY_ASSIGNED_TO_SQL = "SELECT COUNT(*) FROM repair WHERE assigned_to = ? " +
            "AND (? IS NULL OR status = ?)";    

    /**
     * 插入数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int insert(Connection conn, Repair entity) throws SQLException {
        logger.debug("进入insert方法，传入的entity对象: category={}, title={}", entity.getCategory(), entity.getTitle());
        
        setBaseEntityProperties(entity, true);
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(INSERT_SQL, PreparedStatement.RETURN_GENERATED_KEYS);
            logger.debug("调用setEntityParameters前，entity对象的category: {}", entity.getCategory());
            setEntityParameters(ps, entity);
            logger.debug("执行ps.executeUpdate()");
            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                ResultSet generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getLong(1));
                }
            }
            return affectedRows;
        } finally {
            closeResource(null, ps, null);
        }
    }

    /**
     * 更新数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int update(Connection conn, Repair entity) throws SQLException {
        setBaseEntityProperties(entity, false);
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(UPDATE_SQL);
            setUpdateEntityParameters(ps, entity);
            return ps.executeUpdate();
        } finally {
            closeResource(null, ps, null);
        }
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
    public Repair selectById(Connection conn, Long id) throws SQLException {
        return queryForObject(conn, SELECT_BY_ID_SQL, id);
    }

    /**
     * 查询所有数据
     * @param conn 数据库连接
     * @return 实体对象列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Repair> selectAll(Connection conn) throws SQLException {
        return query(conn, "SELECT * FROM repair ORDER BY create_time DESC");
    }

    /**
     * 根据用户ID查询报修记录
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param status 状态（可为null）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 报修记录列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Repair> selectByUserId(Connection conn, Long userId, Integer status, Integer limit, Integer offset) throws SQLException {
        return query(conn, SELECT_BY_USER_ID_SQL, userId, status, status, limit, offset);
    }

    /**
     * 根据状态查询报修记录
     * @param conn 数据库连接
     * @param status 状态
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 报修记录列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Repair> selectByStatus(Connection conn, Integer status, Integer limit, Integer offset) throws SQLException {
        return query(conn, SELECT_BY_STATUS_SQL, status, limit, offset);
    }

    /**
     * 查询所有报修记录（带分页）
     * @param conn 数据库连接
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 报修记录列表
     * @throws SQLException SQLException
     */
    public List<Repair> selectAll(Connection conn, Integer limit, Integer offset) throws SQLException {
        return selectAll(conn, limit, offset, null);
    }
    
    /**
     * 查询所有报修记录（带分页和状态过滤）
     * @param conn 数据库连接
     * @param limit 每页记录数
     * @param offset 偏移量
     * @param status 状态（可为null）
     * @return 报修记录列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Repair> selectAll(Connection conn, Integer limit, Integer offset, Integer status) throws SQLException {
        return query(conn, SELECT_ALL_SQL, status, status, limit, offset);
    }

    /**
     * 统计用户的报修记录数
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param status 状态（可为null）
     * @return 记录数
     * @throws SQLException SQLException
     */
    @Override
    public long countByUserId(Connection conn, Long userId, Integer status) throws SQLException {
        ResultSet rs = null;
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(COUNT_BY_USER_ID_SQL);
            ps.setLong(1, userId);
            ps.setObject(2, status);
            ps.setObject(3, status);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        } finally {
            closeResource(null, ps, rs);
        }
    }

    /**
     * 根据状态统计报修记录数
     * @param conn 数据库连接
     * @param status 状态（可为null）
     * @return 记录数
     * @throws SQLException SQLException
     */
    @Override
    public long countByStatus(Connection conn, Integer status) throws SQLException {
        ResultSet rs = null;
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(COUNT_BY_STATUS_SQL);
            ps.setObject(1, status);
            ps.setObject(2, status);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        } finally {
            closeResource(null, ps, rs);
        }
    }

    /**
     * 统计所有报修记录数
     * @param conn 数据库连接
     * @return 记录数
     * @throws SQLException SQLException
     */
    public long countAll(Connection conn) throws SQLException {
        return countAll(conn, null);
    }
    
    /**
     * 统计所有报修记录数（带状态过滤）
     * @param conn 数据库连接
     * @param status 状态（可为null）
     * @return 记录数
     * @throws SQLException SQLException
     */
    @Override
    public long countAll(Connection conn, Integer status) throws SQLException {
        ResultSet rs = null;
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(COUNT_ALL_SQL);
            ps.setObject(1, status);
            ps.setObject(2, status);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        } finally {
            closeResource(null, ps, rs);
        }
    }

    /**
     * 更新报修状态
     * @param conn 数据库连接
     * @param repairId 报修ID
     * @param status 新状态
     * @param updaterId 更新者ID
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int updateStatus(Connection conn, Long repairId, int status, Long updaterId) throws SQLException {
        return update(conn, UPDATE_STATUS_SQL, status, new Date(), updaterId, repairId);
    }

    /**
     * 指派报修给服务商
     * @param conn 数据库连接
     * @param repairId 报修ID
     * @param serviceProviderId 服务商ID
     * @param updaterId 更新者ID
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int assignTo(Connection conn, Long repairId, Long serviceProviderId, Long updaterId) throws SQLException {
        return update(conn, ASSIGN_TO_SQL, serviceProviderId, new Date(), updaterId, repairId);
    }

    /**
     * 更新报修评价
     * @param conn 数据库连接
     * @param repairId 报修ID
     * @param evaluationContent 评价内容
     * @param evaluationScore 评价分数
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int updateEvaluation(Connection conn, Long repairId, String evaluationContent, Integer evaluationScore) throws SQLException {
        return update(conn, UPDATE_EVALUATION_SQL, evaluationContent, evaluationScore, new Date(), repairId);
    }

    /**
     * 根据指派的服务商ID查询报修记录
     * @param conn 数据库连接
     * @param assignedTo 指派的服务商ID
     * @param status 状态（可为null）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 报修记录列表
     * @throws SQLException SQLException
     */
    @Override
    public List<Repair> selectByAssignedTo(Connection conn, Long assignedTo, Integer status, Integer limit, Integer offset) throws SQLException {
        return query(conn, SELECT_BY_ASSIGNED_TO_SQL, assignedTo, status, status, limit, offset);
    }

    /**
     * 统计指派给指定服务商的报修记录数
     * @param conn 数据库连接
     * @param assignedTo 指派的服务商ID
     * @param status 状态（可为null）
     * @return 记录数
     * @throws SQLException SQLException
     */
    @Override
    public long countByAssignedTo(Connection conn, Long assignedTo, Integer status) throws SQLException {
        ResultSet rs = null;
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(COUNT_BY_ASSIGNED_TO_SQL);
            ps.setLong(1, assignedTo);
            ps.setObject(2, status);
            ps.setObject(3, status);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        } finally {
            closeResource(null, ps, rs);
        }
    }

    /**
     * 设置实体参数（用于插入操作）
     * @param ps PreparedStatement
     * @param entity 实体对象
     * @throws SQLException SQLException
     */
    private void setEntityParameters(PreparedStatement ps, Repair entity) throws SQLException {
        logger.debug("进入setEntityParameters方法，entity的category值: {}", entity.getCategory());
        
        int index = 1;
        ps.setLong(index++, entity.getUserId());
        logger.debug("绑定category参数到索引{}，值为: {}", index - 1, entity.getCategory());
        ps.setString(index++, entity.getCategory());
        ps.setString(index++, entity.getTitle());
        ps.setString(index++, entity.getContent());
        ps.setString(index++, entity.getAddress());
        ps.setInt(index++, entity.getStatus());
        ps.setString(index++, entity.getImages());
        ps.setObject(index++, entity.getAssignedTo());
        ps.setTimestamp(index++, entity.getRepairTime() != null ? new java.sql.Timestamp(entity.getRepairTime().getTime()) : null);
        ps.setTimestamp(index++, entity.getCompletionTime() != null ? new java.sql.Timestamp(entity.getCompletionTime().getTime()) : null);
        ps.setString(index++, entity.getRemark());
        ps.setTimestamp(index++, entity.getCreateTime() != null ? new java.sql.Timestamp(entity.getCreateTime().getTime()) : null);
        ps.setTimestamp(index++, entity.getUpdateTime() != null ? new java.sql.Timestamp(entity.getUpdateTime().getTime()) : null);
        ps.setObject(index++, entity.getCreatorId());
        ps.setObject(index++, entity.getUpdaterId());
    }
    
    /**
     * 设置更新实体参数（用于更新操作）
     * @param ps PreparedStatement
     * @param entity 实体对象
     * @throws SQLException SQLException
     */
    private void setUpdateEntityParameters(PreparedStatement ps, Repair entity) throws SQLException {
        int index = 1;
        ps.setLong(index++, entity.getUserId());
        ps.setString(index++, entity.getCategory());
        ps.setString(index++, entity.getTitle());
        ps.setString(index++, entity.getContent());
        ps.setString(index++, entity.getAddress());
        ps.setInt(index++, entity.getStatus());
        ps.setString(index++, entity.getImages());
        ps.setObject(index++, entity.getAssignedTo());
        ps.setTimestamp(index++, entity.getRepairTime() != null ? new java.sql.Timestamp(entity.getRepairTime().getTime()) : null);
        ps.setTimestamp(index++, entity.getCompletionTime() != null ? new java.sql.Timestamp(entity.getCompletionTime().getTime()) : null);
        ps.setString(index++, entity.getRemark());
        ps.setTimestamp(index++, entity.getUpdateTime() != null ? new java.sql.Timestamp(entity.getUpdateTime().getTime()) : null);
        ps.setObject(index++, entity.getUpdaterId());
        ps.setLong(index++, entity.getId());
    }
}