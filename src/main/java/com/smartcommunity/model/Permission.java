package com.smartcommunity.model;

/**
 * 权限实体类
 */
public class Permission extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 权限类型
    public static final int TYPE_MENU = 1;      // 菜单权限
    public static final int TYPE_OPERATION = 2;  // 操作权限

    // 权限编码
    private String permissionCode;

    // 权限名称
    private String permissionName;

    // 权限类型
    private Integer permissionType;

    // 权限路径（如URL）
    private String permissionPath;

    // 父权限ID
    private Long parentId;

    // 排序
    private Integer sort;

    // 权限描述
    private String description;

    // 是否可用
    private Integer available;

    public String getPermissionCode() {
        return permissionCode;
    }

    public void setPermissionCode(String permissionCode) {
        this.permissionCode = permissionCode;
    }

    public String getPermissionName() {
        return permissionName;
    }

    public void setPermissionName(String permissionName) {
        this.permissionName = permissionName;
    }

    public Integer getPermissionType() {
        return permissionType;
    }

    public void setPermissionType(Integer permissionType) {
        this.permissionType = permissionType;
    }

    public String getPermissionPath() {
        return permissionPath;
    }

    public void setPermissionPath(String permissionPath) {
        this.permissionPath = permissionPath;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getAvailable() {
        return available;
    }

    public void setAvailable(Integer available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return "Permission{" +
                "id=" + getId() +
                ", permissionCode='" + permissionCode + '\'' +
                ", permissionName='" + permissionName + '\'' +
                ", permissionType=" + permissionType +
                ", permissionPath='" + permissionPath + '\'' +
                ", parentId=" + parentId +
                ", sort=" + sort +
                ", description='" + description + '\'' +
                ", available=" + available +
                '}' + super.toString();
    }
}