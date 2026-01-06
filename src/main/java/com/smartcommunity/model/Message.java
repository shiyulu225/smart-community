package com.smartcommunity.model;

import java.util.Date;

/**
 * 消息模型类
 */
public class Message extends BaseEntity {
    // 消息类型
    public static final int TYPE_SYSTEM = 1; // 系统消息
    public static final int TYPE_NOTIFICATION = 2; // 通知
    public static final int TYPE_CHAT = 3; // 聊天消息
    public static final int TYPE_APPLICATION = 4; // 申请消息
    public static final int TYPE_EMERGENCY = 5; // 紧急通知
    
    // 消息状态
    public static final int STATUS_UNREAD = 0; // 未读
    public static final int STATUS_READ = 1; // 已读
    public static final int STATUS_DELETED = 2; // 已删除
    

    private Long senderId; // 发送者ID
    private Long receiverId; // 接收者ID
    private String title; // 消息标题
    private String content; // 消息内容
    private Integer type; // 消息类型
    private Integer status; // 消息状态
    private Boolean important; // 是否重要
    private Date readTime; // 阅读时间
    private String senderName; // 发送者名称（冗余字段，方便查询）
    private String receiverName; // 接收者名称（冗余字段，方便查询）
    
    // 无参构造函数
    public Message() {
    }
    
    // 全参构造函数
    public Message(Long id, Long senderId, Long receiverId, String title, String content, 
                  Integer type, Integer status, Boolean important, Date readTime, 
                  String senderName, String receiverName) {
        super.setId(id);
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.title = title;
        this.content = content;
        this.type = type;
        this.status = status;
        this.important = important;
        this.readTime = readTime;
        this.senderName = senderName;
        this.receiverName = receiverName;
    }
    
    // getter和setter方法
    public Long getId() {
        return super.getId();
    }
    
    public void setId(Long id) {
        super.setId(id);
    }
    
    public Long getSenderId() {
        return senderId;
    }
    
    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }
    
    public Long getReceiverId() {
        return receiverId;
    }
    
    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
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
    
    public Integer getType() {
        return type;
    }
    
    public void setType(Integer type) {
        this.type = type;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public Boolean getImportant() {
        return important;
    }
    
    public void setImportant(Boolean important) {
        this.important = important;
    }
    
    public Date getReadTime() {
        return readTime;
    }
    
    public void setReadTime(Date readTime) {
        this.readTime = readTime;
    }
    
    public String getSenderName() {
        return senderName;
    }
    
    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }
    
    public String getReceiverName() {
        return receiverName;
    }
    
    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }
    
    @Override
    public String toString() {
        return "Message{" +
                "id=" + getId() +
                ", senderId=" + senderId +
                ", receiverId=" + receiverId +
                ", title='" + title + "'" +
                ", content='" + content + "'" +
                ", type=" + type +
                ", status=" + status +
                ", important=" + important +
                ", readTime=" + readTime +
                ", senderName='" + senderName + "'" +
                ", receiverName='" + receiverName + "'" +
                ", createTime=" + getCreateTime() +
                ", updateTime=" + getUpdateTime() +
                "}";
    }
}