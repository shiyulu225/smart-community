package com.smartcommunity.model;

import java.util.Date;

/**
 * 活动照片实体类
 */
public class ActivityPhoto extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 活动照片表特有字段
    private Long activityId;    // 活动ID
    private String photoUrl;    // 照片URL
    private String description; // 照片描述

    // getter和setter方法
    public Long getActivityId() {
        return activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "ActivityPhoto{" +
                "id=" + getId() +
                ", activityId=" + activityId +
                ", photoUrl='" + photoUrl + '\'' +
                ", description='" + description + '\'' +
                ", createTime=" + getCreateTime() +
                ", updateTime=" + getUpdateTime() +
                '}';
    }
}