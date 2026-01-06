package com.smartcommunity.model;

/**
 * 用户-角色关联实体类
 */
public class UserRole extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 用户ID
    private Long userId;

    // 角色ID
    private Long roleId;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    @Override
    public String toString() {
        return "UserRole{" +
                "id=" + getId() +
                ", userId=" + userId +
                ", roleId=" + roleId +
                '}' + super.toString();
    }
}