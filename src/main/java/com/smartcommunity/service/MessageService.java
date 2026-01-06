package com.smartcommunity.service;

import com.smartcommunity.model.Message;

import java.sql.SQLException;
import java.util.List;

/**
 * 消息服务接口
 */
public interface MessageService {
    
    /**
     * 发送消息
     * @param message 消息对象
     * @return 消息ID
     * @throws SQLException SQLException
     */
    Long sendMessage(Message message) throws SQLException;
    
    /**
     * 批量发送消息
     * @param messages 消息列表
     * @return 成功发送的数量
     * @throws SQLException SQLException
     */
    int sendMessageBatch(List<Message> messages) throws SQLException;
    
    /**
     * 发送系统消息
     * @param title 消息标题
     * @param content 消息内容
     * @param important 是否重要
     * @return 成功发送的数量
     * @throws SQLException SQLException
     */
    int sendSystemMessage(String title, String content, Boolean important) throws SQLException;
    
    /**
     * 发送系统消息（指定发送者）
     * @param senderId 发送者ID
     * @param title 消息标题
     * @param content 消息内容
     * @param important 是否重要
     * @return 成功发送的数量
     * @throws SQLException SQLException
     */
    int sendSystemMessage(Long senderId, String title, String content, Boolean important) throws SQLException;
    
    /**
     * 发送紧急通知
     * @param title 通知标题
     * @param content 通知内容
     * @return 成功发送的数量
     * @throws SQLException SQLException
     */
    int sendEmergencyNotification(String title, String content) throws SQLException;
    
    /**
     * 根据ID获取消息
     * @param messageId 消息ID
     * @param userId 用户ID（确保只能查看自己的消息）
     * @return 消息对象
     * @throws SQLException SQLException
     */
    Message getMessageById(Long messageId, Long userId) throws SQLException;
    
    /**
     * 根据接收者ID获取消息列表
     * @param receiverId 接收者ID
     * @param status 消息状态（可选）
     * @param type 消息类型（可选）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 消息列表
     * @throws SQLException SQLException
     */
    List<Message> getMessagesByReceiverId(Long receiverId, Integer status, Integer type, 
                                        Integer pageNum, Integer pageSize) throws SQLException;
    
    /**
     * 获取未读消息数量
     * @param userId 用户ID
     * @return 未读消息数量
     * @throws SQLException SQLException
     */
    int getUnreadMessageCount(Long userId) throws SQLException;
    
    /**
     * 标记消息为已读
     * @param receiverId 接收者ID
     * @param messageIds 消息ID列表（可选，null表示全部未读消息）
     * @return 已读消息数量
     * @throws SQLException SQLException
     */
    int markMessageAsRead(Long receiverId, List<Long> messageIds) throws SQLException;
    
    /**
     * 删除消息（逻辑删除）
     * @param messageId 消息ID
     * @param userId 用户ID（确保只能删除自己的消息）
     * @return 是否删除成功
     * @throws SQLException SQLException
     */
    boolean deleteMessage(Long messageId, Long userId) throws SQLException;
    
    /**
     * 批量删除消息
     * @param messageIds 消息ID列表
     * @param userId 用户ID
     * @return 删除数量
     * @throws SQLException SQLException
     */
    int deleteMessageBatch(List<Long> messageIds, Long userId) throws SQLException;
    
    /**
     * 根据发送者ID获取消息列表
     * @param senderId 发送者ID
     * @param status 消息状态（可选）
     * @param type 消息类型（可选）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 消息列表
     * @throws SQLException SQLException
     */
    List<Message> getMessagesBySenderId(Long senderId, Integer status, Integer type, 
                                      Integer pageNum, Integer pageSize) throws SQLException;
    
    /**
     * 获取系统公告列表
     * @param status 消息状态（可选）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 系统公告列表
     * @throws SQLException SQLException
     */
    List<Message> getSystemAnnouncements(Integer status, Integer pageNum, Integer pageSize) throws SQLException;
}