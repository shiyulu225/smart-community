package com.smartcommunity.dao.impl;

import com.smartcommunity.dao.RolePermissionDAO;
import com.smartcommunity.model.Permission;
import com.smartcommunity.model.RolePermission;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 角色权限关联DAO实现类
 */
public class RolePermissionDAOImpl extends BaseDAOImpl<RolePermission> implements RolePermissionDAO {
    private static final Logger logger = LogManager.getLogger(RolePermissionDAOImpl.class);

    // SQL语句
    private static final String INSERT_SQL = "INSERT INTO `role_permission` (role_id, permission_id, create_time, update_time, creator_id, updater_id, deleted, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String DELETE_SQL = "DELETE FROM `role_permission` WHERE id = ?";
    private static final String UPDATE_SQL = "UPDATE `role_permission` SET role_id = ?, permission_id = ?, update_time = ?, updater_id = ?, version = version + 1 WHERE id = ? AND version = ?";
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM `role_permission` WHERE id = ? AND deleted = 0";
    private static final String SELECT_ALL_SQL = "SELECT * FROM `role_permission` WHERE deleted = 0 ORDER BY create_time DESC";
    private static final String SELECT_BY_ROLE_ID_SQL = "SELECT * FROM `role_permission` WHERE role_id = ? AND deleted = 0";
    private static final String SELECT_BY_PERMISSION_ID_SQL = "SELECT * FROM `role_permission` WHERE permission_id = ? AND deleted = 0";
    private static final String SELECT_PERMISSIONS_BY_ROLE_ID_SQL = "SELECT p.* FROM `permission` p INNER JOIN `role_permission` rp ON p.id = rp.permission_id WHERE rp.role_id = ? AND p.deleted = 0 AND rp.deleted = 0";

    @Override
    public int insert(Connection conn, RolePermission rolePermission) throws SQLException {
        setBaseEntityProperties(rolePermission, true);
        return update(conn, INSERT_SQL, rolePermission.getRoleId(), rolePermission.getPermissionId(), rolePermission.getCreateTime(), rolePermission.getUpdateTime(), rolePermission.getCreatorId(), rolePermission.getUpdaterId(), rolePermission.getDeleted(), rolePermission.getVersion());
    }

    @Override
    public int deleteById(Connection conn, Long id) throws SQLException {
        return update(conn, DELETE_SQL, id);
    }

    @Override
    public int update(Connection conn, RolePermission rolePermission) throws SQLException {
        setBaseEntityProperties(rolePermission, false);
        return update(conn, UPDATE_SQL, rolePermission.getRoleId(), rolePermission.getPermissionId(), rolePermission.getUpdateTime(), rolePermission.getUpdaterId(), rolePermission.getId(), rolePermission.getVersion());
    }

    @Override
    public RolePermission selectById(Connection conn, Long id) throws SQLException {
        return queryForObject(conn, SELECT_BY_ID_SQL, id);
    }

    @Override
    public List<RolePermission> selectAll(Connection conn) throws SQLException {
        return queryForList(conn, SELECT_ALL_SQL);
    }

    @Override
    public List<Permission> getPermissionsByRoleId(Long roleId) {
        try (Connection conn = getConnection()) {
            return queryForList(conn, SELECT_PERMISSIONS_BY_ROLE_ID_SQL, Permission.class, roleId);
        } catch (SQLException e) {
            logger.error("根据角色ID获取权限列表失败: " + e.getMessage(), e);
            return null;
        }
    }

    @Override
    public List<RolePermission> getRolePermissionsByPermissionId(Long permissionId) {
        try (Connection conn = getConnection()) {
            return queryForList(conn, SELECT_BY_PERMISSION_ID_SQL, permissionId);
        } catch (SQLException e) {
            logger.error("根据权限ID获取角色权限关联列表失败: " + e.getMessage(), e);
            return null;
        }
    }

    @Override
    public List<RolePermission> getRolePermissionsByRoleId(Long roleId) {
        try (Connection conn = getConnection()) {
            return queryForList(conn, SELECT_BY_ROLE_ID_SQL, roleId);
        } catch (SQLException e) {
            logger.error("根据角色ID获取角色权限关联列表失败: " + e.getMessage(), e);
            return null;
        }
    }
}