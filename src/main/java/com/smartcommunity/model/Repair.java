package com.smartcommunity.model;

import java.util.Date;

/**
 * 报修实体类
 */
public class Repair extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 报修状态常量
    public static final int STATUS_PENDING = 0;    // 待处理
    public static final int STATUS_PROCESSING = 1; // 处理中
    public static final int STATUS_COMPLETED = 2;  // 已完成
    public static final int STATUS_CANCELLED = 3;  // 已取消

    // 报修表特有字段
    private Long userId;            // 报修用户ID
    private String category;        // 报修类别
    private String title;           // 报修标题
    private String content;         // 报修内容
    private String address;         // 报修地址
    private int status;             // 报修状态
    private String images;          // 图片路径，多个用逗号分隔
    private Long assignedTo;        // 指派给的服务商ID
    private Date repairTime;        // 维修时间
    private Date completionTime;    // 完成时间
    private String remark;          // 备注
    private String evaluationContent; // 评价内容
    private Integer evaluationScore; // 评价分数（0-5分）
    
    // 扩展字段，用于前端显示
    private String residentName;    // 居民姓名
    private String residentPhone;   // 居民电话
    private Date submitTime;        // 提交时间（与createTime对应）

    // getter和setter方法
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public Long getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(Long assignedTo) {
        this.assignedTo = assignedTo;
    }

    public Date getRepairTime() {
        return repairTime;
    }

    public void setRepairTime(Date repairTime) {
        this.repairTime = repairTime;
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

    public String getEvaluationContent() {
        return evaluationContent;
    }

    public void setEvaluationContent(String evaluationContent) {
        this.evaluationContent = evaluationContent;
    }

    public Integer getEvaluationScore() {
        return evaluationScore;
    }

    public void setEvaluationScore(Integer evaluationScore) {
        this.evaluationScore = evaluationScore;
    }

    public String getResidentName() {
        return residentName;
    }

    public void setResidentName(String residentName) {
        this.residentName = residentName;
    }

    public String getResidentPhone() {
        return residentPhone;
    }

    public void setResidentPhone(String residentPhone) {
        this.residentPhone = residentPhone;
    }

    public Date getSubmitTime() {
        return submitTime;
    }

    public void setSubmitTime(Date submitTime) {
        this.submitTime = submitTime;
    }

    @Override
    public String toString() {
        return "Repair{" +
                "id=" + getId() +
                ", userId=" + userId +
                ", category='" + category + '\'' +
                ", title='" + title + '\'' +
                ", status=" + status +
                ", assignedTo=" + assignedTo +
                ", residentName='" + residentName + '\'' +
                ", residentPhone='" + residentPhone + '\'' +
                ", submitTime=" + submitTime +
                ", createTime=" + getCreateTime() +
                ", updateTime=" + getUpdateTime() +
                '}';
    }
}