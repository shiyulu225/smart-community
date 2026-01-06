package com.smartcommunity.model;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 用户实体类
 * 包含居民、物业管理员、服务商三角色
 */
public class User extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 用户角色
    public static final int ROLE_RESIDENT = 1;      // 居民
    public static final int ROLE_PROPERTY = 2;      // 物业管理员
    public static final int ROLE_SERVICE_PROVIDER = 3;  // 服务商
    public static final int ROLE_ADMIN = 4;         // 系统管理员

    // 实名认证状态
    public static final int AUTH_STATUS_UNAUTHORIZED = 0;  // 未认证
    public static final int AUTH_STATUS_APPLYING = 1;       // 审核中
    public static final int AUTH_STATUS_AUTHORIZED = 2;     // 已认证
    public static final int AUTH_STATUS_REJECTED = 3;       // 认证失败

    // 用户基本信息
    private String username;       // 用户名
    private String password;       // 密码（加密后）
    private String salt;           // 盐值
    @JsonProperty("name")
    private String realName;       // 真实姓名
    private String phone;          // 手机号
    private int role;              // 角色
    private String idCard;         // 身份证号
    private String idCardImg;      // 身份证图片路径
    private int authStatus;        // 实名认证状态
    private Date authTime;         // 认证时间
    private String authRemark;     // 认证备注

    // 居民特有信息
    @JsonProperty("building")
    private String buildingNo;     // 楼栋号
    @JsonProperty("unit")
    private String unitNo;         // 单元号
    @JsonProperty("room")
    private String roomNo;         // 房间号
    private Integer householdType;     // 住户类型（1：业主，2：租户）
    private String familyMembers;  // 家庭成员（JSON格式）

    // 物业管理员特有信息
    private String department;     // 部门
    private String position;       // 职位
    private Integer propertyId;        // 所属物业ID
    private String propertyName;   // 所属物业名称

    // 服务商特有信息
    private String companyName;    // 公司名称
    private String businessLicense;// 营业执照
    private String serviceType;    // 服务类型（JSON格式）
    private String serviceScope;   // 服务范围
    private String contactPerson;  // 联系人
    private String contactPhone;   // 联系电话
    private String address;        // 公司地址
    private Double rating;         // 评分

    // 账户状态
    private int status;            // 状态（0：禁用，1：启用）
    private Date lastLoginTime;    // 最后登录时间
    private String lastLoginIp;    // 最后登录IP
    private int loginCount;        // 登录次数

    // getter和setter方法
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }





    public int getRole() {
        return role;
    }

    public void setRole(int role) {
        this.role = role;
    }

    public String getIdCard() {
        return idCard;
    }

    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }

    public String getIdCardImg() {
        return idCardImg;
    }

    public void setIdCardImg(String idCardImg) {
        this.idCardImg = idCardImg;
    }

    public int getAuthStatus() {
        return authStatus;
    }

    public void setAuthStatus(int authStatus) {
        this.authStatus = authStatus;
    }

    public Date getAuthTime() {
        return authTime;
    }

    public void setAuthTime(Date authTime) {
        this.authTime = authTime;
    }

    public String getAuthRemark() {
        return authRemark;
    }

    public void setAuthRemark(String authRemark) {
        this.authRemark = authRemark;
    }

    public String getBuildingNo() {
        return buildingNo;
    }

    public void setBuildingNo(String buildingNo) {
        this.buildingNo = buildingNo;
    }

    public String getUnitNo() {
        return unitNo;
    }

    public void setUnitNo(String unitNo) {
        this.unitNo = unitNo;
    }

    public String getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(String roomNo) {
        this.roomNo = roomNo;
    }

    public Integer getHouseholdType() {
        return householdType;
    }

    public void setHouseholdType(Integer householdType) {
        this.householdType = householdType;
    }

    public String getFamilyMembers() {
        return familyMembers;
    }

    public void setFamilyMembers(String familyMembers) {
        this.familyMembers = familyMembers;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public Integer getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(Integer propertyId) {
        this.propertyId = propertyId;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public void setPropertyName(String propertyName) {
        this.propertyName = propertyName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getBusinessLicense() {
        return businessLicense;
    }

    public void setBusinessLicense(String businessLicense) {
        this.businessLicense = businessLicense;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public String getServiceScope() {
        return serviceScope;
    }

    public void setServiceScope(String serviceScope) {
        this.serviceScope = serviceScope;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Date getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(Date lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public String getLastLoginIp() {
        return lastLoginIp;
    }

    public void setLastLoginIp(String lastLoginIp) {
        this.lastLoginIp = lastLoginIp;
    }

    public int getLoginCount() {
        return loginCount;
    }

    public void setLoginCount(int loginCount) {
        this.loginCount = loginCount;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + getId() +
                ", username='" + username + "'" +
                ", realName='" + realName + "'" +
                ", phone='" + phone + "'" +
                ", role=" + getRoleName() +
                ", authStatus=" + getAuthStatusName() +
                ", createTime=" + getCreateTime() +
                '}';
    }

    /**
     * 获取角色名称
     * @return 角色名称
     */
    public String getRoleName() {
        switch (role) {
            case ROLE_RESIDENT:
                return "居民";
            case ROLE_PROPERTY:
                return "物业管理员";
            case ROLE_SERVICE_PROVIDER:
                return "服务商";
            case ROLE_ADMIN:
                return "系统管理员";
            default:
                return "未知角色";
        }
    }
    
    /**
     * 判断是否为系统管理员角色
     * @return boolean
     */
    public boolean isAdmin() {
        return role == ROLE_ADMIN;
    }

    /**
     * 获取实名认证状态名称
     * @return 认证状态名称
     */
    public String getAuthStatusName() {
        switch (authStatus) {
            case AUTH_STATUS_UNAUTHORIZED:
                return "未认证";
            case AUTH_STATUS_APPLYING:
                return "审核中";
            case AUTH_STATUS_AUTHORIZED:
                return "已认证";
            case AUTH_STATUS_REJECTED:
                return "认证失败";
            default:
                return "未知状态";
        }
    }

    /**
     * 判断是否为居民角色
     * @return boolean
     */
    public boolean isResident() {
        return role == ROLE_RESIDENT;
    }

    /**
     * 判断是否为物业管理员角色
     * @return boolean
     */
    public boolean isProperty() {
        return role == ROLE_PROPERTY;
    }

    /**
     * 判断是否为服务商角色
     * @return boolean
     */
    public boolean isServiceProvider() {
        return role == ROLE_SERVICE_PROVIDER;
    }

    /**
     * 判断是否已实名认证
     * @return boolean
     */
    public boolean isAuthorized() {
        return authStatus == AUTH_STATUS_AUTHORIZED;
    }
}