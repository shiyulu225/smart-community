package com.smartcommunity.model;

import java.util.Date;

/**
 * 技能交换实体类
 */
public class SkillExchange extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 技能交换状态常量
    public static final int STATUS_AVAILABLE = 0;    // 可交换
    public static final int STATUS_EXCHANGING = 1;   // 交换中
    public static final int STATUS_COMPLETED = 2;    // 已完成
    public static final int STATUS_CLOSED = 3;       // 已关闭

    // 技能交换表特有字段
    private Long userId;            // 发布用户ID
    private String skillName;       // 技能名称
    private String skillDescription;// 技能描述
    private String skillType;       // 技能类型
    private String requirements;    // 交换需求
    private String contactInfo;     // 联系方式
    private int status;             // 状态
    private Long exchangedWith;     // 交换对象ID
    private Date exchangeTime;      // 交换时间
    private Date completionTime;    // 完成时间
    private String remark;          // 备注
    private String images;          // 技能展示图片，多个用逗号分隔

    // getter和setter方法
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getSkillDescription() {
        return skillDescription;
    }

    public void setSkillDescription(String skillDescription) {
        this.skillDescription = skillDescription;
    }

    public String getSkillType() {
        return skillType;
    }

    public void setSkillType(String skillType) {
        this.skillType = skillType;
    }

    public String getRequirements() {
        return requirements;
    }

    public void setRequirements(String requirements) {
        this.requirements = requirements;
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

    public Long getExchangedWith() {
        return exchangedWith;
    }

    public void setExchangedWith(Long exchangedWith) {
        this.exchangedWith = exchangedWith;
    }

    public Date getExchangeTime() {
        return exchangeTime;
    }

    public void setExchangeTime(Date exchangeTime) {
        this.exchangeTime = exchangeTime;
    }

    public Date getCompletionTime() {
        return completionTime;
    }

    public void setCompletionTime(Date completionTime) {
        this.completionTime = completionTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    @Override
    public String toString() {
        return "SkillExchange{" +
                "id=" + getId() +
                ", userId=" + userId +
                ", skillName='" + skillName + '\'' +
                ", skillType='" + skillType + '\'' +
                ", status=" + status +
                ", createTime=" + getCreateTime() +
                ", updateTime=" + getUpdateTime() +
                '}';
    }
}