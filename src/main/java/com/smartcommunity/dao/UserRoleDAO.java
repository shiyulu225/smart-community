package com.smartcommunity.dao;

import com.smartcommunity.model.Role;
import com.smartcommunity.model.UserRole;

import java.util.List;

/**
 * 用户角色关联DAO接口
 */
public interface UserRoleDAO extends BaseDAO<UserRole> {
    /**
     * 根据用户ID获取角色列表
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    List<Role> getRolesByUserId(Long userId);

    /**
     * 根据用户ID获取用户角色关联列表
     *
     * @param userId 用户ID
     * @return 用户角色关联列表
     */
    List<UserRole> getUserRolesByUserId(Long userId);

    /**
     * 根据角色ID获取用户角色关联列表
     *
     * @param roleId 角色ID
     * @return 用户角色关联列表
     */
    List<UserRole> getUserRolesByRoleId(Long roleId);
}