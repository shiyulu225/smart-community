package com.smartcommunity.model;

import java.util.Date;

/**
 * 点赞实体类
 */
public class Like extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 点赞相关字段
    private Long userId;
    private Long momentId;

    // getter和setter方法
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getMomentId() {
        return momentId;
    }

    public void setMomentId(Long momentId) {
        this.momentId = momentId;
    }

    @Override
    public String toString() {
        return "Like{" +
                "id=" + getId() +
                ", userId=" + userId +
                ", momentId=" + momentId +
                ", createTime=" + getCreateTime() +
                ", updateTime=" + getUpdateTime() +
                ", deleted=" + getDeleted() +
                ", version=" + getVersion() +
                '}';
    }
}