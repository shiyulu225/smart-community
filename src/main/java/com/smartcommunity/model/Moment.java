package com.smartcommunity.model;

import java.util.Date;

/**
 * 邻里圈动态实体类
 */
public class Moment extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 动态内容
    private Long userId;
    private String content;
    private String images; // JSON格式存储图片路径
    private Integer likeCount;
    private Integer commentCount;
    private boolean isLiked; // 当前用户是否已点赞

    // getter和setter方法
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public Integer getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Integer commentCount) {
        this.commentCount = commentCount;
    }

    public boolean isLiked() {
        return isLiked;
    }

    public void setIsLiked(boolean liked) {
        isLiked = liked;
    }

    @Override
    public String toString() {
        return "Moment{" +
                "id=" + getId() +
                ", userId=" + userId +
                ", content='" + content + '\'' +
                ", images='" + images + '\'' +
                ", likeCount=" + likeCount +
                ", commentCount=" + commentCount +
                ", isLiked=" + isLiked +
                ", createTime=" + getCreateTime() +
                ", updateTime=" + getUpdateTime() +
                ", deleted=" + getDeleted() +
                ", version=" + getVersion() +
                '}';
    }
}