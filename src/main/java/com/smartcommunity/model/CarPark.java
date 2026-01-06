package com.smartcommunity.model;

/**
 * 停车位实体类
 */
public class CarPark extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 停车位状态常量
    public static final int STATUS_AVAILABLE = 0;    // 空闲
    public static final int STATUS_OCCUPIED = 1;      // 已占用

    // 停车位表特有字段
    private String number;        // 停车位编号
    private int status;           // 状态（0：空闲，1：已占用）
    private String remark;        // 备注

    // getter和setter方法
    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Override
    public String toString() {
        return "CarPark{" +
                "id=" + getId() +
                ", number='" + number + '\'' +
                ", status=" + status +
                ", remark='" + remark + '\'' +
                ", createTime=" + getCreateTime() +
                ", updateTime=" + getUpdateTime() +
                '}';
    }
}