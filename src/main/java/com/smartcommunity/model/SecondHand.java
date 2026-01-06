package com.smartcommunity.model;

import java.io.Serializable;
import java.util.Date;

/**
 * 二手市场物品实体类
 */
public class SecondHand extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 物品状态常量
    public static final int STATUS_AVAILABLE = 0;    // 在售
    public static final int STATUS_SOLD = 1;         // 已售出

    // 二手市场表特有字段
    private Long userId;            // 发布者ID
    private String title;           // 物品标题
    private String description;     // 物品描述
    private Double price;           // 物品价格
    private String category;        // 物品分类
    private String image;           // 物品图片
    private String contact;         // 联系方式
    private int status;             // 状态(0:在售,1:已售出)

    // getter和setter方法
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "SecondHand{" +
                "id=" + getId() +
                ", userId=" + userId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", price=" + price +
                ", category='" + category + '\'' +
                ", image='" + image + '\'' +
                ", contact='" + contact + '\'' +
                ", status=" + status +
                ", createTime=" + getCreateTime() +
                ", updateTime=" + getUpdateTime() +
                '}';
    }
}