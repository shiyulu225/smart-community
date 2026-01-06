package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.UserPropertyDAO;
import com.smartcommunity.model.UserProperty;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 物业费DAO实现类
 */
public class UserPropertyDAOImpl extends BaseDAOImpl<UserProperty> implements UserPropertyDAO {
    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO user_property (user_id, amount, payment_cycle, payment_status, " +
            "payment_time, due_date, property_name, remark, create_time, update_time, creator_id, updater_id) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_SQL = "UPDATE user_property SET user_id = ?, amount = ?, payment_cycle = ?, " +
            "payment_status = ?, payment_time = ?, due_date = ?, property_name = ?, remark = ?, " +
            "update_time = ?, updater_id = ? WHERE id = ?";
    
    private static final String DELETE_SQL = "DELETE FROM user_property WHERE id = ?";
    
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM user_property WHERE id = ?";
    
    private static final String SELECT_BY_USER_ID_SQL = "SELECT * FROM user_property WHERE user_id = ? " +
            "AND (? IS NULL OR payment_status = ?) " +
            "ORDER BY create_time DESC " +
            "LIMIT ? OFFSET ?";
    
    private static final String SELECT_UNPAID_BY_USER_ID_SQL = "SELECT * FROM user_property WHERE user_id = ? " +
            "AND payment_status = ? " +
            "ORDER BY due_date";
    
    private static final String UPDATE_PAYMENT_STATUS_SQL = "UPDATE user_property SET payment_status = ?, payment_time = ?, " +
            "update_time = ?, updater_id = ? WHERE id = ?";
    
    private static final String COUNT_BY_USER_ID_SQL = "SELECT COUNT(*) FROM user_property WHERE user_id = ? " +
            "AND (? IS NULL OR payment_status = ?)";

    /**
     * 插入数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int insert(Connection conn, UserProperty entity) throws SQLException {
        setBaseEntityProperties(entity, true);
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(INSERT_SQL, PreparedStatement.RETURN_GENERATED_KEYS);
            setEntityParameters(ps, entity);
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
    public int update(Connection conn, UserProperty entity) throws SQLException {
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
    public UserProperty selectById(Connection conn, Long id) throws SQLException {
        return queryForObject(conn, SELECT_BY_ID_SQL, id);
    }

    /**
     * 查询所有数据
     * @param conn 数据库连接
     * @return 实体对象列表
     * @throws SQLException SQLException
     */
    @Override
    public List<UserProperty> selectAll(Connection conn) throws SQLException {
        return query(conn, "SELECT * FROM user_property ORDER BY create_time DESC");
    }

    /**
     * 根据用户ID查询物业费记录
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param status 状态（可为null）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 物业费记录列表
     * @throws SQLException SQLException
     */
    @Override
    public List<UserProperty> selectByUserId(Connection conn, Long userId, Integer status, Integer limit, Integer offset) throws SQLException {
        return query(conn, SELECT_BY_USER_ID_SQL, userId, status, status, limit, offset);
    }

    /**
     * 查询用户未缴的物业费
     * @param conn 数据库连接
     * @param userId 用户ID
     * @return 未缴物业费记录列表
     * @throws SQLException SQLException
     */
    @Override
    public List<UserProperty> selectUnpaidByUserId(Connection conn, Long userId) throws SQLException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<UserProperty> list = new ArrayList<>();

        try {
            ps = conn.prepareStatement(SELECT_UNPAID_BY_USER_ID_SQL);
            ps.setLong(1, userId);
            ps.setInt(2, UserProperty.PAYMENT_STATUS_UNPAID);
            rs = ps.executeQuery();

            while (rs.next()) {
                UserProperty property = new UserProperty();
                property.setId(rs.getLong("id"));
                property.setUserId(rs.getLong("user_id"));
                property.setAmount(rs.getDouble("amount"));
                property.setPaymentCycle(rs.getString("payment_cycle"));
                property.setPaymentStatus(rs.getInt("payment_status"));
                property.setPaymentTime(rs.getTimestamp("payment_time"));
                property.setDueDate(rs.getTimestamp("due_date"));
                property.setPropertyName(rs.getString("property_name"));
                property.setRemark(rs.getString("remark"));
                property.setCreateTime(rs.getTimestamp("create_time"));
                property.setUpdateTime(rs.getTimestamp("update_time"));
                property.setCreatorId(rs.getLong("creator_id"));
                property.setUpdaterId(rs.getLong("updater_id"));
                list.add(property);
            }
        } finally {
            closeResource(null, ps, rs);
        }
        return list;
    }

    /**
     * 更新物业费缴纳状态
     * @param conn 数据库连接
     * @param id 物业费ID
     * @param paymentStatus 缴纳状态
     * @param paymentTime 缴纳时间
     * @param updaterId 更新者ID
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int updatePaymentStatus(Connection conn, Long id, int paymentStatus, java.util.Date paymentTime, Long updaterId) throws SQLException {
        return update(conn, UPDATE_PAYMENT_STATUS_SQL, paymentStatus, 
                paymentTime != null ? new Timestamp(paymentTime.getTime()) : null, 
                new Timestamp(System.currentTimeMillis()), updaterId, id);
    }

    /**
     * 根据用户ID统计物业费记录数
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
     * 设置实体参数（用于插入操作）
     * @param ps PreparedStatement
     * @param entity 实体对象
     * @throws SQLException SQLException
     */
    private void setEntityParameters(PreparedStatement ps, UserProperty entity) throws SQLException {
        int index = 1;
        ps.setLong(index++, entity.getUserId());
        ps.setDouble(index++, entity.getAmount());
        ps.setString(index++, entity.getPaymentCycle());
        ps.setInt(index++, entity.getPaymentStatus());
        ps.setTimestamp(index++, entity.getPaymentTime() != null ? new Timestamp(entity.getPaymentTime().getTime()) : null);
        ps.setTimestamp(index++, entity.getDueDate() != null ? new Timestamp(entity.getDueDate().getTime()) : null);
        ps.setString(index++, entity.getPropertyName());
        ps.setString(index++, entity.getRemark());
        ps.setTimestamp(index++, entity.getCreateTime() != null ? new Timestamp(entity.getCreateTime().getTime()) : null);
        ps.setTimestamp(index++, entity.getUpdateTime() != null ? new Timestamp(entity.getUpdateTime().getTime()) : null);
        ps.setObject(index++, entity.getCreatorId());
        ps.setObject(index++, entity.getUpdaterId());
    }
    
    /**
     * 设置更新实体参数（用于更新操作）
     * @param ps PreparedStatement
     * @param entity 实体对象
     * @throws SQLException SQLException
     */
    private void setUpdateEntityParameters(PreparedStatement ps, UserProperty entity) throws SQLException {
        int index = 1;
        ps.setLong(index++, entity.getUserId());
        ps.setDouble(index++, entity.getAmount());
        ps.setString(index++, entity.getPaymentCycle());
        ps.setInt(index++, entity.getPaymentStatus());
        ps.setTimestamp(index++, entity.getPaymentTime() != null ? new Timestamp(entity.getPaymentTime().getTime()) : null);
        ps.setTimestamp(index++, entity.getDueDate() != null ? new Timestamp(entity.getDueDate().getTime()) : null);
        ps.setString(index++, entity.getPropertyName());
        ps.setString(index++, entity.getRemark());
        ps.setTimestamp(index++, entity.getUpdateTime() != null ? new Timestamp(entity.getUpdateTime().getTime()) : null);
        ps.setObject(index++, entity.getUpdaterId());
        ps.setLong(index++, entity.getId());
    }
}