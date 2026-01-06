package com.smartcommunity.dao;

import com.smartcommunity.model.Message;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 消息数据访问接口
 */
public interface MessageDAO extends BaseDAO<Message> {
    
    /**
     * 根据接收者ID查询消息列表
     * @param conn 数据库连接
     * @param receiverId 接收者ID
     * @param status 消息状态（可选）
     * @param type 消息类型（可选）
     * @param limit 限制数量
     * @param offset 偏移量
     * @return 消息列表
     * @throws SQLException SQLException
     */
    List<Message> selectByReceiverId(Connection conn, Long receiverId, Integer status, 
                                   Integer type, Integer limit, Integer offset) throws SQLException;
    
    /**
     * 根据接收者ID统计未读消息数量
     * @param conn 数据库连接
     * @param receiverId 接收者ID
     * @return 未读消息数量
     * @throws SQLException SQLException
     */
    int countUnreadByReceiverId(Connection conn, Long receiverId) throws SQLException;
    
    /**
     * 根据接收者ID标记消息为已读
     * @param conn 数据库连接
     * @param receiverId 接收者ID
     * @param messageIds 消息ID列表（可选，null表示全部未读消息）
     * @return 更新数量
     * @throws SQLException SQLException
     */
    int updateStatusToRead(Connection conn, Long receiverId, List<Long> messageIds) throws SQLException;
    
    /**
     * 根据发送者ID获取消息列表
     * @param conn 数据库连接
     * @param senderId 发送者ID
     * @param status 消息状态（可选）
     * @param type 消息类型（可选）
     * @param limit 限制数量
     * @param offset 偏移量
     * @return 消息列表
     * @throws SQLException SQLException
     */
    List<Message> selectBySenderId(Connection conn, Long senderId, Integer status, Integer type, Integer limit, Integer offset) throws SQLException;
    
    /**
     * 获取所有系统公告列表
     * @param conn 数据库连接
     * @param status 消息状态（可选）
     * @param limit 限制数量
     * @param offset 偏移量
     * @return 公告列表
     * @throws SQLException SQLException
     */
    List<Message> selectSystemAnnouncements(Connection conn, Integer status, Integer limit, Integer offset) throws SQLException;
    
    /**
     * 根据ID列表批量删除消息（逻辑删除）
     * @param conn 数据库连接
     * @param messageIds 消息ID列表
     * @param userId 用户ID（确保只能删除自己的消息）
     * @return 删除数量
     * @throws SQLException SQLException
     */
    int batchDelete(Connection conn, List<Long> messageIds, Long userId) throws SQLException;
    
    /**
     * 发送系统消息给所有用户
     * @param conn 数据库连接
     * @param message 消息对象
     * @return 发送数量
     * @throws SQLException SQLException
     */
    int sendSystemMessage(Connection conn, Message message) throws SQLException;
}