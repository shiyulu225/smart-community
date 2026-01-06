package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.LostFoundDAO;
import com.smartcommunity.model.LostFound;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 失物招领DAO实现类
 */
public class LostFoundDAOImpl extends BaseDAOImpl<LostFound> implements LostFoundDAO {
    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO lost_found (user_id, item_name, description, location, time, contact_info, status, images, create_time, update_time) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_SQL = "UPDATE lost_found SET item_name = ?, description = ?, location = ?, time = ?, " +
            "contact_info = ?, status = ?, images = ?, update_time = ? WHERE id = ?";
    
    private static final String DELETE_SQL = "DELETE FROM lost_found WHERE id = ?";
    
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM lost_found WHERE id = ?";
    
    private static final String SELECT_BY_USER_ID_SQL = "SELECT * FROM lost_found WHERE user_id = ? ORDER BY create_time DESC";
    
    private static final String SELECT_BY_STATUS_SQL = "SELECT * FROM lost_found WHERE status = ? ORDER BY create_time DESC";
    
    private static final String SEARCH_SQL = "SELECT * FROM lost_found WHERE " +
            "(item_name LIKE ? OR description LIKE ? OR location LIKE ?) " +
            "ORDER BY create_time DESC";
    
    private static final String UPDATE_STATUS_SQL = "UPDATE lost_found SET status = ?, update_time = ? WHERE id = ?";
    
    private static final String UPDATE_CLAIM_SQL = "UPDATE lost_found SET status = ?, claimer_id = ?, update_time = ? WHERE id = ?";

    /**
     * 插入数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int insert(Connection conn, LostFound entity) throws SQLException {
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
    public int update(Connection conn, LostFound entity) throws SQLException {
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
    public LostFound selectById(Connection conn, Long id) throws SQLException {
        List<LostFound> list = query(conn, SELECT_BY_ID_SQL, id);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 根据用户ID获取失物招领列表
     * @param userId 用户ID
     * @return 失物招领列表
     * @throws SQLException SQL异常
     */
    @Override
    public List<LostFound> getByUserId(Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = getConnection();
            return query(conn, SELECT_BY_USER_ID_SQL, userId);
        } finally {
            closeResource(conn, null, null);
        }
    }

    /**
     * 根据状态获取失物招领列表
     * @param status 状态
     * @return 失物招领列表
     * @throws SQLException SQL异常
     */
    @Override
    public List<LostFound> getByStatus(int status) throws SQLException {
        Connection conn = null;
        try {
            conn = getConnection();
            return query(conn, SELECT_BY_STATUS_SQL, status);
        } finally {
            closeResource(conn, null, null);
        }
    }

    /**
     * 搜索失物招领
     * @param keyword 搜索关键词
     * @return 失物招领列表
     * @throws SQLException SQL异常
     */
    @Override
    public List<LostFound> search(String keyword) throws SQLException {
        Connection conn = null;
        try {
            conn = getConnection();
            String likeKeyword = "%" + keyword + "%";
            return query(conn, SEARCH_SQL, likeKeyword, likeKeyword, likeKeyword);
        } finally {
            closeResource(conn, null, null);
        }
    }

    /**
     * 更新失物招领状态
     * @param id 失物招领ID
     * @param status 状态
     * @return 更新结果
     * @throws SQLException SQL异常
     */
    @Override
    public boolean updateStatus(Long id, int status) throws SQLException {
        Connection conn = null;
        try {
            conn = getConnection();
            int rows = update(conn, UPDATE_STATUS_SQL, status, new Date(), id);
            return rows > 0;
        } finally {
            closeResource(conn, null, null);
        }
    }

    /**
     * 更新失物招领认领信息
     * @param id 失物招领ID
     * @param claimerId 认领人ID
     * @return 更新结果
     * @throws SQLException SQL异常
     */
    @Override
    public boolean updateClaim(Long id, Long claimerId) throws SQLException {
        Connection conn = null;
        try {
            conn = getConnection();
            int rows = update(conn, UPDATE_CLAIM_SQL, 
                    LostFound.STATUS_RETURNED, 
                    claimerId, 
                    new Date(), 
                    id);
            return rows > 0;
        } finally {
            closeResource(conn, null, null);
        }
    }
    
    /**
     * 查询所有数据
     * @param conn 数据库连接
     * @return 实体对象列表
     * @throws SQLException SQLException
     */
    @Override
    public List<LostFound> selectAll(Connection conn) throws SQLException {
        if (conn == null) {
            conn = getConnection();
            try {
                return query(conn, "SELECT * FROM lost_found ORDER BY create_time DESC");
            } finally {
                closeResource(conn, null, null);
            }
        } else {
            return query(conn, "SELECT * FROM lost_found ORDER BY create_time DESC");
        }
    }
    
    /**
     * 查询所有数据（无Connection参数版本）
     * @return 实体对象列表
     * @throws SQLException SQLException
     */
    public List<LostFound> selectAll() throws SQLException {
        Connection conn = null;
        try {
            conn = getConnection();
            return selectAll(conn);
        } finally {
            closeResource(conn, null, null);
        }
    }

    /**
     * 设置插入实体参数
     * @param ps PreparedStatement
     * @param entity 实体对象
     * @throws SQLException SQLException
     */
    private void setEntityParameters(PreparedStatement ps, LostFound entity) throws SQLException {
        int index = 1;
        ps.setLong(index++, entity.getUserId());
        ps.setString(index++, entity.getItemName());
        ps.setString(index++, entity.getDescription());
        ps.setString(index++, entity.getLocation());
        ps.setTimestamp(index++, new java.sql.Timestamp(entity.getTime().getTime()));
        ps.setString(index++, entity.getContactInfo());
        ps.setInt(index++, entity.getStatus());
        ps.setString(index++, entity.getImages());
        ps.setTimestamp(index++, new java.sql.Timestamp(entity.getCreateTime().getTime()));
        ps.setTimestamp(index++, new java.sql.Timestamp(entity.getUpdateTime().getTime()));
    }

    /**
     * 设置更新实体参数
     * @param ps PreparedStatement
     * @param entity 实体对象
     * @throws SQLException SQLException
     */
    private void setUpdateEntityParameters(PreparedStatement ps, LostFound entity) throws SQLException {
        int index = 1;
        ps.setString(index++, entity.getItemName());
        ps.setString(index++, entity.getDescription());
        ps.setString(index++, entity.getLocation());
        ps.setTimestamp(index++, new java.sql.Timestamp(entity.getTime().getTime()));
        ps.setString(index++, entity.getContactInfo());
        ps.setInt(index++, entity.getStatus());
        ps.setString(index++, entity.getImages());
        ps.setTimestamp(index++, new java.sql.Timestamp(entity.getUpdateTime().getTime()));
        ps.setLong(index++, entity.getId());
    }

    /**
     * 将ResultSet映射为实体对象
     * @param rs ResultSet
     * @return 实体对象
     * @throws SQLException SQLException
     */
    public LostFound mapResultSetToEntity(ResultSet rs) throws SQLException {
        LostFound entity = new LostFound();
        entity.setId(rs.getLong("id"));
        entity.setUserId(rs.getLong("user_id"));
        entity.setItemName(rs.getString("item_name"));
        entity.setDescription(rs.getString("description"));
        entity.setLocation(rs.getString("location"));
        entity.setTime(rs.getTimestamp("time"));
        entity.setContactInfo(rs.getString("contact_info"));
        entity.setStatus(rs.getInt("status"));
        entity.setClaimerId(rs.getObject("claimer_id") != null ? rs.getLong("claimer_id") : null);
        entity.setImages(rs.getString("images"));
        entity.setCreateTime(rs.getTimestamp("create_time"));
        entity.setUpdateTime(rs.getTimestamp("update_time"));
        return entity;
    }
}