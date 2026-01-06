package com.smartcommunity.model;

import java.util.Date;

/**
 * 访客实体类
 */
public class Visitor extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 访客表特有字段
    private String name;           // 访客姓名
    private String phone;          // 手机号
    private Date visitTime;        // 来访时间
    private Long residentId;       // 居民ID（登记该访客的居民）
    private String remark;         // 备注

    // getter和setter方法
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Date getVisitTime() {
        return visitTime;
    }

    public void setVisitTime(Date visitTime) {
        this.visitTime = visitTime;
    }

    public Long getResidentId() {
        return residentId;
    }

    public void setResidentId(Long residentId) {
        this.residentId = residentId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Override
    public String toString() {
        return "Visitor{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", phone='" + phone + '\'' +
                ", visitTime=" + visitTime +
                ", residentId=" + residentId +
                ", remark='" + remark + '\'' +
                ", createTime=" + getCreateTime() +
                ", updateTime=" + getUpdateTime() +
                '}';
    }
}