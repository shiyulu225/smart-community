package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.SecondHandDAO;
import com.smartcommunity.model.SecondHand;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * 二手市场物品DAO实现类
 */
public class SecondHandDAOImpl extends BaseDAOImpl<SecondHand> implements SecondHandDAO {
    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO second_hand (user_id, title, description, price, category, image, contact, status, create_time, update_time) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_SQL = "UPDATE second_hand SET title = ?, description = ?, price = ?, category = ?, " +
            "image = ?, contact = ?, status = ?, update_time = ? WHERE id = ?";
    
    private static final String DELETE_SQL = "DELETE FROM second_hand WHERE id = ?";
    
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM second_hand WHERE id = ?";
    
    private static final String SELECT_BY_CONDITION_SQL = "SELECT * FROM second_hand " +
            "WHERE status = ? " +
            "AND (? IS NULL OR category = ?) " +
            "AND (? IS NULL OR price >= ?) " +
            "AND (? IS NULL OR price <= ?) " +
            "ORDER BY create_time DESC " +
            "LIMIT ? OFFSET ?";
    
    private static final String COUNT_BY_CONDITION_SQL = "SELECT COUNT(*) FROM second_hand " +
            "WHERE status = ? " +
            "AND (? IS NULL OR category = ?) " +
            "AND (? IS NULL OR price >= ?) " +
            "AND (? IS NULL OR price <= ?)";
    
    private static final String SELECT_BY_USER_ID_SQL = "SELECT * FROM second_hand WHERE user_id = ? " +
            "AND (? IS NULL OR status = ?) " +
            "ORDER BY create_time DESC " +
            "LIMIT ? OFFSET ?";
    
    private static final String UPDATE_STATUS_SQL = "UPDATE second_hand SET status = ?, update_time = ? WHERE id = ?";

    /**
     * 插入数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int insert(Connection conn, SecondHand entity) throws SQLException {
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
    public int update(Connection conn, SecondHand entity) throws SQLException {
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
    public SecondHand selectById(Connection conn, Long id) throws SQLException {
        List<SecondHand> list = query(conn, SELECT_BY_ID_SQL, id);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 根据条件查询二手物品列表
     * @param conn 数据库连接
     * @param category 分类（可为null）
     * @param minPrice 最低价格（可为null）
     * @param maxPrice 最高价格（可为null）
     * @param status 状态（可为null，0:在售,1:已售出）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 二手物品列表
     * @throws SQLException SQLException
     */
    @Override
    public List<SecondHand> selectByCondition(Connection conn, String category, Double minPrice, Double maxPrice, Integer status, Integer limit, Integer offset) throws SQLException {
        return query(conn, SELECT_BY_CONDITION_SQL,
                status != null ? status : SecondHand.STATUS_AVAILABLE,
                category, category,
                minPrice, minPrice,
                maxPrice, maxPrice,
                limit, offset);
    }

    /**
     * 根据条件统计二手物品数量
     * @param conn 数据库连接
     * @param category 分类（可为null）
     * @param minPrice 最低价格（可为null）
     * @param maxPrice 最高价格（可为null）
     * @param status 状态（可为null，0:在售,1:已售出）
     * @return 物品数量
     * @throws SQLException SQLException
     */
    @Override
    public long countByCondition(Connection conn, String category, Double minPrice, Double maxPrice, Integer status) throws SQLException {
        // 使用query方法获取计数，然后转换为long类型
        List<SecondHand> list = query(conn, COUNT_BY_CONDITION_SQL,
                status != null ? status : SecondHand.STATUS_AVAILABLE,
                category, category,
                minPrice, minPrice,
                maxPrice, maxPrice);
        if (list.isEmpty() || list.get(0).getId() == null) {
            return 0;
        }
        return list.get(0).getId();
    }

    /**
     * 根据用户ID查询发布的二手物品
     * @param conn 数据库连接
     * @param userId 用户ID
     * @param status 状态（可为null，0:在售,1:已售出）
     * @param limit 每页记录数
     * @param offset 偏移量
     * @return 二手物品列表
     * @throws SQLException SQLException
     */
    @Override
    public List<SecondHand> selectByUserId(Connection conn, Long userId, Integer status, Integer limit, Integer offset) throws SQLException {
        return query(conn, SELECT_BY_USER_ID_SQL,
                userId, status, status, limit, offset);
    }

    /**
     * 更新二手物品状态
     * @param conn 数据库连接
     * @param id 物品ID
     * @param status 状态（0:在售,1:已售出）
     * @param updaterId 更新者ID
     * @return 更新的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int updateStatus(Connection conn, Long id, int status, Long updaterId) throws SQLException {
        return update(conn, UPDATE_STATUS_SQL, status, new java.util.Date(), id);
    }

    /**
     * 设置插入实体参数
     * @param ps PreparedStatement
     * @param entity 实体对象
     * @throws SQLException SQLException
     */
    private void setEntityParameters(PreparedStatement ps, SecondHand entity) throws SQLException {
        int index = 1;
        ps.setLong(index++, entity.getUserId());
        ps.setString(index++, entity.getTitle());
        ps.setString(index++, entity.getDescription());
        ps.setDouble(index++, entity.getPrice());
        ps.setString(index++, entity.getCategory());
        ps.setString(index++, entity.getImage());
        ps.setString(index++, entity.getContact());
        ps.setInt(index++, entity.getStatus());
        ps.setTimestamp(index++, new java.sql.Timestamp(entity.getCreateTime().getTime()));
        ps.setTimestamp(index++, new java.sql.Timestamp(entity.getUpdateTime().getTime()));
    }

    /**
     * 设置更新实体参数
     * @param ps PreparedStatement
     * @param entity 实体对象
     * @throws SQLException SQLException
     */
    private void setUpdateEntityParameters(PreparedStatement ps, SecondHand entity) throws SQLException {
        int index = 1;
        ps.setString(index++, entity.getTitle());
        ps.setString(index++, entity.getDescription());
        ps.setDouble(index++, entity.getPrice());
        ps.setString(index++, entity.getCategory());
        ps.setString(index++, entity.getImage());
        ps.setString(index++, entity.getContact());
        ps.setInt(index++, entity.getStatus());
        ps.setTimestamp(index++, new java.sql.Timestamp(entity.getUpdateTime().getTime()));
        ps.setLong(index++, entity.getId());
    }

    /**
     * 将ResultSet映射为实体对象
     * @param rs ResultSet
     * @return 实体对象
     * @throws SQLException SQLException
     */
    private SecondHand mapResultSetToEntity(ResultSet rs) throws SQLException {
        SecondHand entity = new SecondHand();
        entity.setId(rs.getLong("id"));
        entity.setUserId(rs.getLong("user_id"));
        entity.setTitle(rs.getString("title"));
        entity.setDescription(rs.getString("description"));
        entity.setPrice(rs.getDouble("price"));
        entity.setCategory(rs.getString("category"));
        entity.setImage(rs.getString("image"));
        entity.setContact(rs.getString("contact"));
        entity.setStatus(rs.getInt("status"));
        entity.setCreateTime(rs.getTimestamp("create_time"));
        entity.setUpdateTime(rs.getTimestamp("update_time"));
        return entity;
    }
}