package com.smartcommunity.dao;

import com.smartcommunity.model.Role;

/**
 * 角色DAO接口
 */
public interface RoleDAO extends BaseDAO<Role> {
    /**
     * 根据角色编码获取角色
     *
     * @param roleCode 角色编码
     * @return 角色对象
     */
    Role getByRoleCode(String roleCode);

    /**
     * 根据角色名称获取角色
     *
     * @param roleName 角色名称
     * @return 角色对象
     */
    Role getByRoleName(String roleName);
}