package com.smartcommunity.model;

import java.util.Date;

/**
 * 活动评价实体类
 */
public class ActivityReview extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 活动评价表特有字段
    private Long activityId;    // 活动ID
    private Long userId;        // 用户ID
    private Integer rating;     // 评分（1-5分）
    private String comment;     // 评价内容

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

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    @Override
    public String toString() {
        return "ActivityReview{" +
                "id=" + getId() +
                ", activityId=" + activityId +
                ", userId=" + userId +
                ", rating=" + rating +
                ", comment='" + comment + '\'' +
                ", createTime=" + getCreateTime() +
                ", updateTime=" + getUpdateTime() +
                '}';
    }
}