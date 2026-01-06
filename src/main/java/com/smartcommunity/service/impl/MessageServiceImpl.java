package com.smartcommunity.service.impl;

import com.smartcommunity.dao.MessageDAO;
import com.smartcommunity.dao.UserDAO;
import com.smartcommunity.dao.impl.MessageDAOImpl;
import com.smartcommunity.dao.impl.UserDAOImpl;
import com.smartcommunity.model.Message;
import com.smartcommunity.model.User;
import com.smartcommunity.service.MessageService;
import com.smartcommunity.utils.DBUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 消息服务实现类
 */
public class MessageServiceImpl implements MessageService {
    private static final Logger logger = LogManager.getLogger(MessageServiceImpl.class);
    private MessageDAO messageDAO = new MessageDAOImpl();
    private UserDAO userDAO = new UserDAOImpl();

    @Override
    public Long sendMessage(Message message) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 设置默认值
            if (message.getStatus() == null) {
                message.setStatus(Message.STATUS_UNREAD);
            }
            if (message.getImportant() == null) {
                message.setImportant(false);
            }
            if (message.getDeleted() == null) {
                message.setDeleted(0);
            }
            if (message.getVersion() == null) {
                message.setVersion(1);
            }
            if (message.getCreatorId() == null && message.getSenderId() != null) {
                message.setCreatorId(message.getSenderId());
            }
            if (message.getUpdaterId() == null && message.getSenderId() != null) {
                message.setUpdaterId(message.getSenderId());
            }
            message.setCreateTime(new Date());
            message.setUpdateTime(new Date());

            // 设置发送者和接收者名称
            if (message.getSenderId() != null) {
                User sender = userDAO.selectById(conn, message.getSenderId());
                if (sender != null) {
                    message.setSenderName(sender.getUsername());
                }
            }
            if (message.getReceiverId() != null) {
                User receiver = userDAO.selectById(conn, message.getReceiverId());
                if (receiver != null) {
                    message.setReceiverName(receiver.getUsername());
                }
            }

            // 插入消息
            int rows = messageDAO.insert(conn, message);
            Long messageId = message.getId();
            
            DBUtil.commitTransaction(conn);
            
            // 发送WebSocket消息通知
            if (message.getReceiverId() != null) {
                try {
                    // 导入WebSocket类并推送消息
                    Class.forName("com.smartcommunity.websocket.MessageWebSocket");
                    java.lang.reflect.Method pushMethod = Class.forName("com.smartcommunity.websocket.MessageWebSocket")
                            .getMethod("pushMessage", Long.class, Message.class);
                    pushMethod.invoke(null, message.getReceiverId(), message);
                } catch (Exception e) {
                    logger.warn("WebSocket推送消息失败: " + e.getMessage());
                }
            }
            
            return messageId;
        } catch (SQLException e) {
            logger.error("发送消息失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public int sendMessageBatch(List<Message> messages) throws SQLException {
        if (messages == null || messages.isEmpty()) {
            return 0;
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            int count = 0;
            for (Message message : messages) {
                // 设置默认值
                if (message.getStatus() == null) {
                    message.setStatus(Message.STATUS_UNREAD);
                }
                if (message.getImportant() == null) {
                    message.setImportant(false);
                }
                message.setCreateTime(new Date());
                message.setUpdateTime(new Date());

                // 设置发送者和接收者名称
                if (message.getSenderId() != null) {
                    User sender = userDAO.selectById(conn, message.getSenderId());
                    if (sender != null) {
                        message.setSenderName(sender.getUsername());
                    }
                }
                if (message.getReceiverId() != null) {
                    User receiver = userDAO.selectById(conn, message.getReceiverId());
                    if (receiver != null) {
                        message.setReceiverName(receiver.getUsername());
                    }
                }

                // 插入消息
                messageDAO.insert(conn, message);
                count++;
            }
            
            DBUtil.commitTransaction(conn);
            return count;
        } catch (SQLException e) {
            logger.error("批量发送消息失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public int sendSystemMessage(String title, String content, Boolean important) throws SQLException {
        // 向后兼容，调用新方法并传递0L作为发送者ID
        return sendSystemMessage(0L, title, content, important);
    }
    
    @Override
    public int sendSystemMessage(Long senderId, String title, String content, Boolean important) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 获取所有用户ID
            List<User> users = userDAO.selectAll(conn);
            if (users == null || users.isEmpty()) {
                DBUtil.commitTransaction(conn);
                return 0;
            }

            int count = 0;
            for (User user : users) {
                Message message = new Message();
                message.setSenderId(senderId); // 使用传入的发送者ID
                message.setReceiverId(user.getId());
                message.setTitle(title);
                message.setContent(content);
                message.setType(Message.TYPE_SYSTEM);
                message.setStatus(Message.STATUS_UNREAD);
                message.setImportant(important != null ? important : false);
                
                // 如果发送者ID是0，表示系统消息，否则使用实际发送者信息
                if (senderId == 0) {
                    message.setSenderName("系统");
                    message.setCreatorId(0L);
                    message.setUpdaterId(0L);
                } else {
                    // 获取发送者信息
                    User sender = userDAO.selectById(conn, senderId);
                    if (sender != null) {
                        message.setSenderName(sender.getUsername());
                    } else {
                        message.setSenderName("未知用户");
                    }
                    message.setCreatorId(senderId);
                    message.setUpdaterId(senderId);
                }
                
                message.setReceiverName(user.getUsername());
                message.setCreateTime(new Date());
                message.setUpdateTime(new Date());
                message.setDeleted(0);
                message.setVersion(1);

                messageDAO.insert(conn, message);
                count++;
            }
            
            DBUtil.commitTransaction(conn);
            
            // 发送WebSocket消息通知给所有在线用户
            try {
                Class.forName("com.smartcommunity.websocket.MessageWebSocket");
                java.lang.reflect.Field sessionMapField = Class.forName("com.smartcommunity.websocket.MessageWebSocket")
                        .getDeclaredField("SESSION_MAP");
                sessionMapField.setAccessible(true);
                @SuppressWarnings("unchecked")
                java.util.Map<Long, ?> sessionMap = (java.util.Map<Long, ?>) sessionMapField.get(null);
                
                for (User user : users) {
                    if (sessionMap.containsKey(user.getId())) {
                        Message message = new Message();
                        message.setSenderId(0L);
                        message.setReceiverId(user.getId());
                        message.setTitle(title);
                        message.setContent(content);
                        message.setType(Message.TYPE_SYSTEM);
                        message.setStatus(Message.STATUS_UNREAD);
                        message.setImportant(important != null ? important : false);
                        message.setSenderName("系统");
                        message.setReceiverName(user.getUsername());
                        message.setCreateTime(new Date());
                        message.setUpdateTime(new Date());
                        
                        java.lang.reflect.Method pushMethod = Class.forName("com.smartcommunity.websocket.MessageWebSocket")
                                .getMethod("pushMessage", Long.class, Message.class);
                        pushMethod.invoke(null, user.getId(), message);
                    }
                }
            } catch (Exception e) {
                logger.warn("WebSocket推送系统消息失败: " + e.getMessage());
            }
            
            return count;
        } catch (SQLException e) {
            logger.error("发送系统消息失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public int sendEmergencyNotification(String title, String content) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 获取所有用户ID
            List<User> users = userDAO.selectAll(conn);
            if (users == null || users.isEmpty()) {
                DBUtil.commitTransaction(conn);
                return 0;
            }

            int count = 0;
            for (User user : users) {
                Message message = new Message();
                message.setSenderId(0L); // 系统消息的发送者ID为0
                message.setReceiverId(user.getId());
                message.setTitle(title);
                message.setContent(content);
                message.setType(Message.TYPE_EMERGENCY);
                message.setStatus(Message.STATUS_UNREAD);
                message.setImportant(true); // 紧急通知默认重要
                message.setSenderName("系统");
                message.setReceiverName(user.getUsername());
                message.setCreateTime(new Date());
                message.setUpdateTime(new Date());
                message.setCreatorId(0L); // 系统消息的创建者ID为0
                message.setUpdaterId(0L); // 系统消息的更新者ID为0
                message.setDeleted(0);
                message.setVersion(1);

                messageDAO.insert(conn, message);
                count++;
            }
            
            DBUtil.commitTransaction(conn);
            
            // 发送WebSocket消息通知给所有在线用户
            try {
                // 使用MessageWebSocket的broadcastEmergencyNotification方法广播紧急通知
                Class.forName("com.smartcommunity.websocket.MessageWebSocket");
                java.lang.reflect.Method broadcastMethod = Class.forName("com.smartcommunity.websocket.MessageWebSocket")
                        .getMethod("broadcastEmergencyNotification", String.class);
                broadcastMethod.invoke(null, content);
            } catch (Exception e) {
                logger.warn("WebSocket推送紧急通知失败: " + e.getMessage());
            }
            
            return count;
        } catch (SQLException e) {
            logger.error("发送紧急通知失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public Message getMessageById(Long messageId, Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            Message message = messageDAO.selectById(conn, messageId);
            
            if (message == null) {
                return null;
            }
            
            // 验证用户是否有权限查看该消息
            // 系统公告（type=1）允许所有登录用户查看
            boolean isSystemAnnouncement = message.getType() == Message.TYPE_SYSTEM;
            boolean hasPermission = message.getSenderId().equals(userId) || 
                                 message.getReceiverId().equals(userId) || 
                                 isSystemAnnouncement;
            
            if (!hasPermission) {
                return null;
            }
            
            // 如果是接收者且消息未读，标记为已读
            if (message.getReceiverId().equals(userId) && message.getStatus() == Message.STATUS_UNREAD) {
                message.setStatus(Message.STATUS_READ);
                message.setReadTime(new Date());
                message.setUpdateTime(new Date());
                messageDAO.update(conn, message);
            }
            
            return message;
        } catch (SQLException e) {
            logger.error("获取消息失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Message> getMessagesByReceiverId(Long receiverId, Integer status, Integer type, 
                                               Integer pageNum, Integer pageSize) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            
            // 计算分页参数
            int limit = pageSize != null ? pageSize : 10;
            int offset = (pageNum != null && pageNum > 0) ? (pageNum - 1) * limit : 0;
            
            return messageDAO.selectByReceiverId(conn, receiverId, status, type, limit, offset);
        } catch (SQLException e) {
            logger.error("获取消息列表失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public int getUnreadMessageCount(Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return messageDAO.countUnreadByReceiverId(conn, userId);
        } catch (SQLException e) {
            logger.error("获取未读消息数量失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public int markMessageAsRead(Long receiverId, List<Long> messageIds) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);
            
            int count = messageDAO.updateStatusToRead(conn, receiverId, messageIds);
            
            DBUtil.commitTransaction(conn);
            return count;
        } catch (SQLException e) {
            logger.error("标记消息为已读失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean deleteMessage(Long messageId, Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);
            
            // 验证用户是否有权限删除该消息
            Message message = messageDAO.selectById(conn, messageId);
            if (message == null || (!message.getSenderId().equals(userId) && !message.getReceiverId().equals(userId))) {
                return false;
            }
            
            // 逻辑删除消息
            message.setStatus(Message.STATUS_DELETED);
            message.setUpdateTime(new Date());
            int result = messageDAO.update(conn, message);
            
            DBUtil.commitTransaction(conn);
            return result > 0;
        } catch (SQLException e) {
            logger.error("删除消息失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public int deleteMessageBatch(List<Long> messageIds, Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);
            
            int count = messageDAO.batchDelete(conn, messageIds, userId);
            
            DBUtil.commitTransaction(conn);
            return count;
        } catch (SQLException e) {
            logger.error("批量删除消息失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Message> getMessagesBySenderId(Long senderId, Integer status, Integer type, 
                                             Integer pageNum, Integer pageSize) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            
            // 计算分页参数
            int limit = pageSize != null ? pageSize : 10;
            int offset = (pageNum != null && pageNum > 0) ? (pageNum - 1) * limit : 0;
            
            return messageDAO.selectBySenderId(conn, senderId, status, type, limit, offset);
        } catch (SQLException e) {
            logger.error("获取发送消息列表失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    @Override
    public List<Message> getSystemAnnouncements(Integer status, Integer pageNum, Integer pageSize) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            
            // 计算分页参数
            int limit = pageSize != null ? pageSize : 10;
            int offset = (pageNum != null && pageNum > 0) ? (pageNum - 1) * limit : 0;
            
            logger.info("准备查询系统公告 - status: {}, pageNum: {}, pageSize: {}, limit: {}, offset: {}", 
                      status, pageNum, pageSize, limit, offset);
            List<Message> announcements = messageDAO.selectSystemAnnouncements(conn, status, limit, offset);
            logger.info("查询系统公告完成 - 返回数量: {}", announcements != null ? announcements.size() : 0);
            if (announcements != null && !announcements.isEmpty()) {
                logger.info("第一条公告详情: id={}, title={}, type={}, status={}", 
                          announcements.get(0).getId(), 
                          announcements.get(0).getTitle(),
                          announcements.get(0).getType(),
                          announcements.get(0).getStatus());
            }
            return announcements;
        } catch (SQLException e) {
            logger.error("获取系统公告列表失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
}