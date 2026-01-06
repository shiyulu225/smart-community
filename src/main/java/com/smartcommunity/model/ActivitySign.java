package com.smartcommunity.model;

import java.util.Date;

/**
 * 活动报名实体类
 */
public class ActivitySign extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 报名状态常量
    public static final int STATUS_PENDING = 0;    // 未审核
    public static final int STATUS_APPROVED = 1;   // 已通过
    public static final int STATUS_REJECTED = 2;   // 已拒绝

    // 活动报名表特有字段
    private Long activityId;    // 活动ID
    private Long userId;        // 用户ID
    private Integer status; // 报名状态（0：未审核，1：已通过，2：已拒绝）
    private Date checkinTime;    // 签到时间

    // getter和setter方法
    public Long getActivityId() {
        return activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getCheckinTime() {
        return checkinTime;
    }

    public void setCheckinTime(Date checkinTime) {
        this.checkinTime = checkinTime;
    }

    @Override
    public String toString() {
        return "ActivitySign{" +
                "id=" + getId() +
                ", activityId=" + activityId +
                ", userId=" + userId +
                ", status=" + status +
                ", checkinTime=" + checkinTime +
                ", createTime=" + getCreateTime() +
                ", updateTime=" + getUpdateTime() +
                '}';
    }
}