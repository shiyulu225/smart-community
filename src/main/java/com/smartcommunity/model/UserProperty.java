package com.smartcommunity.model;

import java.util.Date;

/**
 * 物业费实体类
 */
public class UserProperty extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 缴费状态常量
    public static final int PAYMENT_STATUS_UNPAID = 0;    // 未缴纳
    public static final int PAYMENT_STATUS_PAID = 1;      // 已缴纳
    public static final int PAYMENT_STATUS_OVERDUE = 2;   // 逾期未缴

    // 缴费周期常量
    public static final String CYCLE_MONTHLY = "monthly";    // 月缴
    public static final String CYCLE_QUARTERLY = "quarterly";   // 季缴
    public static final String CYCLE_YEARLY = "yearly";      // 年缴

    // 物业费表特有字段
    private Long userId;            // 用户ID
    private Double amount;          // 缴费金额
    private String paymentCycle;       // 缴费周期（monthly：月缴，quarterly：季缴，yearly：年缴）
    private int paymentStatus;      // 缴费状态（0：未缴纳，1：已缴纳，2：逾期未缴）
    private Date paymentTime;       // 缴费时间
    private Date dueDate;           // 缴费截止日期
    private String propertyName;    // 物业名称
    private String remark;          // 备注

    // getter和setter方法
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getPaymentCycle() {
        return paymentCycle;
    }

    public void setPaymentCycle(String paymentCycle) {
        this.paymentCycle = paymentCycle;
    }

    public int getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(int paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public Date getPaymentTime() {
        return paymentTime;
    }

    public void setPaymentTime(Date paymentTime) {
        this.paymentTime = paymentTime;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public void setPropertyName(String propertyName) {
        this.propertyName = propertyName;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Override
    public String toString() {
        return "UserProperty{" +
                "id=" + getId() +
                ", userId=" + userId +
                ", amount=" + amount +
                ", paymentCycle='" + paymentCycle + '\'' +
                ", paymentStatus=" + paymentStatus +
                ", paymentTime=" + paymentTime +
                ", dueDate=" + dueDate +
                ", createTime=" + getCreateTime() +
                ", updateTime=" + getUpdateTime() +
                '}';
    }
}