package com.smartcommunity.dao;

import com.smartcommunity.model.Permission;
import com.smartcommunity.model.RolePermission;

import java.util.List;

/**
 * 角色权限关联DAO接口
 */
public interface RolePermissionDAO extends BaseDAO<RolePermission> {
    /**
     * 根据角色ID获取权限列表
     *
     * @param roleId 角色ID
     * @return 权限列表
     */
    List<Permission> getPermissionsByRoleId(Long roleId);

    /**
     * 根据权限ID获取角色权限关联列表
     *
     * @param permissionId 权限ID
     * @return 角色权限关联列表
     */
    List<RolePermission> getRolePermissionsByPermissionId(Long permissionId);

    /**
     * 根据角色ID获取角色权限关联列表
     *
     * @param roleId 角色ID
     * @return 角色权限关联列表
     */
    List<RolePermission> getRolePermissionsByRoleId(Long roleId);
}