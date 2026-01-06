package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.UserRoleDAO;
import com.smartcommunity.model.Role;
import com.smartcommunity.model.UserRole;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 用户角色关联DAO实现类
 */
public class UserRoleDAOImpl extends BaseDAOImpl<UserRole> implements UserRoleDAO {
    private static final Logger logger = LogManager.getLogger(UserRoleDAOImpl.class);

    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO `user_role` (user_id, role_id, create_time, update_time, creator_id, updater_id, deleted, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String DELETE_SQL = "DELETE FROM `user_role` WHERE id = ?";
    private static final String UPDATE_SQL = "UPDATE `user_role` SET user_id = ?, role_id = ?, update_time = ?, updater_id = ?, version = version + 1 WHERE id = ? AND version = ?";
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM `user_role` WHERE id = ? AND deleted = 0";
    private static final String SELECT_ALL_SQL = "SELECT * FROM `user_role` WHERE deleted = 0 ORDER BY create_time DESC";
    private static final String SELECT_BY_USER_ID_SQL = "SELECT * FROM `user_role` WHERE user_id = ? AND deleted = 0";
    private static final String SELECT_ROLES_BY_USER_ID_SQL = "SELECT r.* FROM `role` r INNER JOIN `user_role` ur ON r.id = ur.role_id WHERE ur.user_id = ? AND r.deleted = 0 AND ur.deleted = 0";

    @Override
    public int insert(Connection conn, UserRole userRole) throws SQLException {
        setBaseEntityProperties(userRole, true);
        return update(conn, INSERT_SQL, userRole.getUserId(), userRole.getRoleId(), userRole.getCreateTime(), userRole.getUpdateTime(), userRole.getCreatorId(), userRole.getUpdaterId(), userRole.getDeleted(), userRole.getVersion());
    }

    @Override
    public int deleteById(Connection conn, Long id) throws SQLException {
        return update(conn, DELETE_SQL, id);
    }

    @Override
    public int update(Connection conn, UserRole userRole) throws SQLException {
        setBaseEntityProperties(userRole, false);
        return update(conn, UPDATE_SQL, userRole.getUserId(), userRole.getRoleId(), userRole.getUpdateTime(), userRole.getUpdaterId(), userRole.getId(), userRole.getVersion());
    }

    @Override
    public UserRole selectById(Connection conn, Long id) throws SQLException {
        return queryForObject(conn, SELECT_BY_ID_SQL, id);
    }

    @Override
    public List<UserRole> selectAll(Connection conn) throws SQLException {
        return queryForList(conn, SELECT_ALL_SQL);
    }

    @Override
    public List<Role> getRolesByUserId(Long userId) {
        try (Connection conn = getConnection()) {
            return queryForList(conn, SELECT_ROLES_BY_USER_ID_SQL, Role.class, userId);
        } catch (SQLException e) {
            logger.error("根据用户ID获取角色列表失败: " + e.getMessage(), e);
            return null;
        }
    }

    @Override
    public List<UserRole> getUserRolesByUserId(Long userId) {
        try (Connection conn = getConnection()) {
            return queryForList(conn, SELECT_BY_USER_ID_SQL, userId);
        } catch (SQLException e) {
            logger.error("根据用户ID获取用户角色关联列表失败: " + e.getMessage(), e);
            return null;
        }
    }

    @Override
    public List<UserRole> getUserRolesByRoleId(Long roleId) {
        String sql = "SELECT * FROM `user_role` WHERE role_id = ? AND deleted = 0";
        try (Connection conn = getConnection()) {
            return queryForList(conn, sql, roleId);
        } catch (SQLException e) {
            logger.error("根据角色ID获取用户角色关联列表失败: " + e.getMessage(), e);
            return null;
        }
    }
}