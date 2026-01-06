package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.RoleDAO;
import com.smartcommunity.model.Role;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 角色DAO实现类
 */
public class RoleDAOImpl extends BaseDAOImpl<Role> implements RoleDAO {
    private static final Logger logger = LogManager.getLogger(RoleDAOImpl.class);

    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO `role` (role_code, role_name, description, available, create_time, update_time, creator_id, updater_id, deleted, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String DELETE_SQL = "DELETE FROM `role` WHERE id = ?";
    private static final String UPDATE_SQL = "UPDATE `role` SET role_code = ?, role_name = ?, description = ?, available = ?, update_time = ?, updater_id = ?, version = version + 1 WHERE id = ? AND version = ?";
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM `role` WHERE id = ? AND deleted = 0";
    private static final String SELECT_ALL_SQL = "SELECT * FROM `role` WHERE deleted = 0 ORDER BY create_time DESC";
    private static final String SELECT_BY_ROLE_CODE_SQL = "SELECT * FROM `role` WHERE role_code = ? AND deleted = 0";
    private static final String SELECT_BY_ROLE_NAME_SQL = "SELECT * FROM `role` WHERE role_name = ? AND deleted = 0";

    @Override
    public int insert(Connection conn, Role role) throws SQLException {
        setBaseEntityProperties(role, true);
        return update(conn, INSERT_SQL, role.getRoleCode(), role.getRoleName(), role.getDescription(), role.getAvailable(), role.getCreateTime(), role.getUpdateTime(), role.getCreatorId(), role.getUpdaterId(), role.getDeleted(), role.getVersion());
    }

    @Override
    public int deleteById(Connection conn, Long id) throws SQLException {
        return update(conn, DELETE_SQL, id);
    }

    @Override
    public int update(Connection conn, Role role) throws SQLException {
        setBaseEntityProperties(role, false);
        return update(conn, UPDATE_SQL, role.getRoleCode(), role.getRoleName(), role.getDescription(), role.getAvailable(), role.getUpdateTime(), role.getUpdaterId(), role.getId(), role.getVersion());
    }

    @Override
    public Role selectById(Connection conn, Long id) throws SQLException {
        return queryForObject(conn, SELECT_BY_ID_SQL, id);
    }

    @Override
    public List<Role> selectAll(Connection conn) throws SQLException {
        return queryForList(conn, SELECT_ALL_SQL);
    }

    @Override
    public Role getByRoleCode(String roleCode) {
        try (Connection conn = getConnection()) {
            return queryForObject(conn, SELECT_BY_ROLE_CODE_SQL, roleCode);
        } catch (SQLException e) {
            logger.error("根据角色编码获取角色失败: " + e.getMessage(), e);
            return null;
        }
    }

    @Override
    public Role getByRoleName(String roleName) {
        try (Connection conn = getConnection()) {
            return queryForObject(conn, SELECT_BY_ROLE_NAME_SQL, roleName);
        } catch (SQLException e) {
            logger.error("根据角色名称获取角色失败: " + e.getMessage(), e);
            return null;
        }
    }
}