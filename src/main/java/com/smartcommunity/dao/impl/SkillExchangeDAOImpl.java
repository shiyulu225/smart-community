package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.SkillExchangeDAO;
import com.smartcommunity.model.SkillExchange;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 技能交换DAO实现类
 */
public class SkillExchangeDAOImpl extends BaseDAOImpl<SkillExchange> implements SkillExchangeDAO {
    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO skill_exchange (user_id, skill_name, skill_description, skill_type, requirements, contact_info, status, images, create_time, update_time) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_SQL = "UPDATE skill_exchange SET skill_name = ?, skill_description = ?, skill_type = ?, requirements = ?, " +
            "contact_info = ?, status = ?, images = ?, update_time = ? WHERE id = ?";
    
    private static final String DELETE_SQL = "DELETE FROM skill_exchange WHERE id = ?";
    
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM skill_exchange WHERE id = ?";
    
    private static final String SELECT_BY_USER_ID_SQL = "SELECT * FROM skill_exchange WHERE user_id = ? ORDER BY create_time DESC";
    
    private static final String SELECT_BY_SKILL_TYPE_SQL = "SELECT * FROM skill_exchange WHERE skill_type = ? AND status = ? ORDER BY create_time DESC";
    
    private static final String SELECT_BY_STATUS_SQL = "SELECT * FROM skill_exchange WHERE status = ? ORDER BY create_time DESC";
    
    private static final String SEARCH_SQL = "SELECT * FROM skill_exchange WHERE status = ? AND " +
            "(skill_name LIKE ? OR skill_description LIKE ? OR requirements LIKE ?) " +
            "ORDER BY create_time DESC";
    
    private static final String UPDATE_STATUS_SQL = "UPDATE skill_exchange SET status = ?, update_time = ? WHERE id = ?";
    
    private static final String UPDATE_COMPLETION_SQL = "UPDATE skill_exchange SET status = ?, exchanged_with = ?, exchange_time = ?, completion_time = ?, update_time = ? WHERE id = ?";

    /**
     * 插入数据
     * @param conn 数据库连接
     * @param entity 实体对象
     * @return 插入的记录数
     * @throws SQLException SQLException
     */
    @Override
    public int insert(Connection conn, SkillExchange entity) throws SQLException {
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
    public int update(Connection conn, SkillExchange entity) throws SQLException {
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
    public SkillExchange selectById(Connection conn, Long id) throws SQLException {
        List<SkillExchange> list = query(conn, SELECT_BY_ID_SQL, id);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 根据用户ID获取技能交换列表
     * @param userId 用户ID
     * @return 技能交换列表
     * @throws SQLException SQL异常
     */
    @Override
    public List<SkillExchange> getByUserId(Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = getConnection();
            return query(conn, SELECT_BY_USER_ID_SQL, userId);
        } finally {
            closeResource(conn, null, null);
        }
    }

    /**
     * 根据技能类型获取技能交换列表
     * @param skillType 技能类型
     * @return 技能交换列表
     * @throws SQLException SQL异常
     */
    @Override
    public List<SkillExchange> getBySkillType(String skillType) throws SQLException {
        Connection conn = null;
        try {
            conn = getConnection();
            return query(conn, SELECT_BY_SKILL_TYPE_SQL, skillType, SkillExchange.STATUS_AVAILABLE);
        } finally {
            closeResource(conn, null, null);
        }
    }

    /**
     * 根据状态获取技能交换列表
     * @param status 状态
     * @return 技能交换列表
     * @throws SQLException SQL异常
     */
    @Override
    public List<SkillExchange> getByStatus(int status) throws SQLException {
        Connection conn = null;
        try {
            conn = getConnection();
            return query(conn, SELECT_BY_STATUS_SQL, status);
        } finally {
            closeResource(conn, null, null);
        }
    }

    /**
     * 搜索技能交换
     * @param keyword 搜索关键词
     * @return 技能交换列表
     * @throws SQLException SQL异常
     */
    @Override
    public List<SkillExchange> search(String keyword) throws SQLException {
        Connection conn = null;
        try {
            conn = getConnection();
            String likeKeyword = "%" + keyword + "%";
            return query(conn, SEARCH_SQL, SkillExchange.STATUS_AVAILABLE, likeKeyword, likeKeyword, likeKeyword);
        } finally {
            closeResource(conn, null, null);
        }
    }

    /**
     * 更新技能交换状态
     * @param id 技能交换ID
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
     * 更新技能交换完成信息
     * @param id 技能交换ID
     * @param exchangedWith 交换对象ID
     * @param completionTime 完成时间
     * @return 更新结果
     * @throws SQLException SQL异常
     */
    @Override
    public boolean updateCompletion(Long id, Long exchangedWith, Date completionTime) throws SQLException {
        Connection conn = null;
        try {
            conn = getConnection();
            int rows = update(conn, UPDATE_COMPLETION_SQL, 
                    SkillExchange.STATUS_COMPLETED, 
                    exchangedWith, 
                    new Date(), 
                    completionTime, 
                    new Date(), 
                    id);
            return rows > 0;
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
    private void setEntityParameters(PreparedStatement ps, SkillExchange entity) throws SQLException {
        int index = 1;
        ps.setLong(index++, entity.getUserId());
        ps.setString(index++, entity.getSkillName());
        ps.setString(index++, entity.getSkillDescription());
        ps.setString(index++, entity.getSkillType());
        ps.setString(index++, entity.getRequirements());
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
    private void setUpdateEntityParameters(PreparedStatement ps, SkillExchange entity) throws SQLException {
        int index = 1;
        ps.setString(index++, entity.getSkillName());
        ps.setString(index++, entity.getSkillDescription());
        ps.setString(index++, entity.getSkillType());
        ps.setString(index++, entity.getRequirements());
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
    public SkillExchange mapResultSetToEntity(ResultSet rs) throws SQLException {
        SkillExchange entity = new SkillExchange();
        entity.setId(rs.getLong("id"));
        entity.setUserId(rs.getLong("user_id"));
        entity.setSkillName(rs.getString("skill_name"));
        entity.setSkillDescription(rs.getString("skill_description"));
        entity.setSkillType(rs.getString("skill_type"));
        entity.setRequirements(rs.getString("requirements"));
        entity.setContactInfo(rs.getString("contact_info"));
        entity.setStatus(rs.getInt("status"));
        entity.setExchangedWith(rs.getObject("exchanged_with") != null ? rs.getLong("exchanged_with") : null);
        entity.setExchangeTime(rs.getTimestamp("exchange_time"));
        entity.setCompletionTime(rs.getTimestamp("completion_time"));
        entity.setRemark(rs.getString("remark"));
        entity.setImages(rs.getString("images"));
        entity.setCreateTime(rs.getTimestamp("create_time"));
        entity.setUpdateTime(rs.getTimestamp("update_time"));
        return entity;
    }
}