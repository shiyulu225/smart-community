package com.smartcommunity.model;

import java.util.Date;

/**
 * 失物招领实体类
 */
public class LostFound extends BaseEntity {
    // 状态常量
    public static final int STATUS_LOST = 0; // 丢失
    public static final int STATUS_FOUND = 1; // 已找到
    public static final int STATUS_RETURNED = 2; // 已归还
    
    // 主键
    private Long id;
    
    // 发布者用户ID
    private Long userId;
    
    // 物品名称
    private String itemName;
    
    // 物品描述
    private String description;
    
    // 物品图片（多个图片用逗号分隔）
    private String images;
    
    // 丢失/发现地点
    private String location;
    
    // 丢失/发现时间
    private Date time;
    
    // 联系信息
    private String contactInfo;
    
    // 状态（0-丢失，1-已找到，2-已归还）
    private int status;
    
    // 认领人ID
    private Long claimerId;
    
    // 创建时间
    private Date createTime;
    
    // 更新时间
    private Date updateTime;
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getItemName() {
        return itemName;
    }
    
    public void setItemName(String itemName) {
        this.itemName = itemName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getImages() {
        return images;
    }
    
    public void setImages(String images) {
        this.images = images;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public Date getTime() {
        return time;
    }
    
    public void setTime(Date time) {
        this.time = time;
    }
    
    public String getContactInfo() {
        return contactInfo;
    }
    
    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }
    
    public int getStatus() {
        return status;
    }
    
    public void setStatus(int status) {
        this.status = status;
    }
    
    public Long getClaimerId() {
        return claimerId;
    }
    
    public void setClaimerId(Long claimerId) {
        this.claimerId = claimerId;
    }
    
    public Date getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
    
    public Date getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
