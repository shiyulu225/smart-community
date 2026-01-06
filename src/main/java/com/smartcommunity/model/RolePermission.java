package com.smartcommunity.model;

/**
 * 角色-权限关联实体类
 */
public class RolePermission extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 角色ID
    private Long roleId;

    // 权限ID
    private Long permissionId;

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Long getPermissionId() {
        return permissionId;
    }

    public void setPermissionId(Long permissionId) {
        this.permissionId = permissionId;
    }

    @Override
    public String toString() {
        return "RolePermission{" +
                "id=" + getId() +
                ", roleId=" + roleId +
                ", permissionId=" + permissionId +
                '}' + super.toString();
    }
}