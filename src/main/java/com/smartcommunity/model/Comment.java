package com.smartcommunity.model;

import java.util.Date;

/**
 * 评论实体类
 */
public class Comment extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 评论相关字段
    private Long userId;
    private Long momentId;
    private String content;
    private Long parentId; // 父评论ID，用于回复功能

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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    @Override
    public String toString() {
        return "Comment{" +
                "id=" + getId() +
                ", userId=" + userId +
                ", momentId=" + momentId +
                ", content='" + content + '\'' +
                ", parentId=" + parentId +
                ", createTime=" + getCreateTime() +
                ", updateTime=" + getUpdateTime() +
                ", deleted=" + getDeleted() +
                ", version=" + getVersion() +
                '}';
    }
}