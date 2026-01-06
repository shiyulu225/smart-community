package com.smartcommunity.model;

/**
 * 推荐实体类
 */
public class Recommendation {
    // 推荐类型常量
    public static final int RECOMMEND_TYPE_ACTIVITY = 1;    // 活动推荐
    public static final int RECOMMEND_TYPE_SERVICE = 2;      // 服务推荐
    public static final int RECOMMEND_TYPE_MAINTENANCE = 3;  // 维修推荐
    
    private Long id;              // 推荐内容ID
    private String title;         // 推荐内容标题
    private String description;   // 推荐内容描述
    private Integer type;         // 推荐类型（1：活动，2：服务，3：维修）
    private String imageUrl;      // 推荐内容图片URL
    private String targetUrl;     // 推荐内容目标链接
    private Double score;         // 推荐分数
    
    // getter和setter方法
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Integer getType() {
        return type;
    }
    
    public void setType(Integer type) {
        this.type = type;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public String getTargetUrl() {
        return targetUrl;
    }
    
    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
    }
    
    public Double getScore() {
        return score;
    }
    
    public void setScore(Double score) {
        this.score = score;
    }
    
    @Override
    public String toString() {
        return "Recommendation{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", type=" + type +
                ", imageUrl='" + imageUrl + '\'' +
                ", targetUrl='" + targetUrl + '\'' +
                ", score=" + score +
                '}';
    }
}