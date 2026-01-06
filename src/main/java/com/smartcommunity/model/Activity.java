package com.smartcommunity.model;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 活动实体类
 */
public class Activity extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 活动状态常量
    public static final int STATUS_DRAFT = 0;        // 草稿
    public static final int STATUS_PUBLISHED = 1;    // 已发布
    public static final int STATUS_CLOSED = 2;       // 已关闭
    public static final int STATUS_CANCELED = 3;     // 已取消

    // 创建者类型常量
    public static final int CREATOR_TYPE_PROPERTY = 1;    // 物业
    public static final int CREATOR_TYPE_RESIDENT = 2;     // 居民

    // 活动表特有字段
    private String title;                // 活动名称
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date startTime;              // 开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date endTime;                // 结束时间
    private String location;             // 活动地点
    private String description;          // 活动描述
    private Integer maxParticipants;     // 报名人数限制
    private Integer currentParticipants = 0; // 当前报名人数
    private Integer status;              // 活动状态
    private Integer creatorType;         // 创建者类型（1：物业，2：居民）

    // getter和setter方法
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(Integer maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public Integer getCurrentParticipants() {
        return currentParticipants != null ? currentParticipants : 0;
    }

    public void setCurrentParticipants(Integer currentParticipants) {
        this.currentParticipants = currentParticipants;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getCreatorType() {
        return creatorType;
    }

    public void setCreatorType(Integer creatorType) {
        this.creatorType = creatorType;
    }

    @Override
    public String toString() {
        return "Activity{" +
                "id=" + getId() +
                ", title='" + title + '\'' +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", location='" + location + '\'' +
                ", description='" + description + '\'' +
                ", maxParticipants=" + maxParticipants +
                ", currentParticipants=" + currentParticipants +
                ", status=" + status +
                ", creatorType=" + creatorType +
                ", createTime=" + getCreateTime() +
                ", updateTime=" + getUpdateTime() +
                '}';
    }
}