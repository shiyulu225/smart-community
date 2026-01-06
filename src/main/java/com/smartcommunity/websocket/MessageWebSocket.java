package com.smartcommunity.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcommunity.model.Message;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * WebSocket消息推送服务
 * 用于实时推送消息通知给用户
 */
@ServerEndpoint(value = "/ws/messages/{userId}")
public class MessageWebSocket {
    private static final Logger logger = LogManager.getLogger(MessageWebSocket.class);
    private static final ConcurrentHashMap<Long, Session> SESSION_MAP = new ConcurrentHashMap<>();
    private static final AtomicInteger ONLINE_COUNT = new AtomicInteger(0);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    
    private Long userId;
    private Session session;
    
    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(@PathParam("userId") String userIdStr, Session session) {
        this.session = session;
        try {
            this.userId = Long.parseLong(userIdStr);
            SESSION_MAP.put(this.userId, session);
            int count = ONLINE_COUNT.incrementAndGet();
            logger.info("用户 {} 建立WebSocket连接，当前在线人数: {}", userId, count);
        } catch (NumberFormatException e) {
            logger.error("无效的用户ID: {}", userIdStr, e);
            try {
                session.close(new CloseReason(CloseReason.CloseCodes.CANNOT_ACCEPT, "无效的用户ID"));
            } catch (IOException ex) {
                logger.error("关闭WebSocket连接失败", ex);
            }
        }
    }
    
    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose() {
        if (this.userId != null) {
            SESSION_MAP.remove(this.userId);
            int count = ONLINE_COUNT.decrementAndGet();
            logger.info("用户 {} 关闭WebSocket连接，当前在线人数: {}", this.userId, count);
        }
    }
    
    /**
     * 收到客户端消息后调用的方法
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        logger.info("收到用户 {} 的WebSocket消息: {}", this.userId, message);
        try {
            session.getBasicRemote().sendText(OBJECT_MAPPER.writeValueAsString("服务器已收到消息"));
        } catch (IOException e) {
            logger.error("回复WebSocket消息失败", e);
        }
    }
    
    /**
     * 发生错误时调用
     */
    @OnError
    public void onError(Session session, Throwable error) {
        logger.error("WebSocket发生错误，用户: {}", this.userId, error);
        if (this.userId != null) {
            SESSION_MAP.remove(this.userId);
            ONLINE_COUNT.decrementAndGet();
        }
    }
    
    /**
     * 向指定用户推送消息
     */
    public static boolean pushMessage(Long userId, Message message) {
        Session session = SESSION_MAP.get(userId);
        if (session != null && session.isOpen()) {
            try {
                String messageJson = OBJECT_MAPPER.writeValueAsString(message);
                session.getBasicRemote().sendText(messageJson);
                logger.info("向用户 {} 推送消息成功: {}", userId, messageJson);
                return true;
            } catch (IOException e) {
                logger.error("向用户 {} 推送消息失败", userId, e);
                return false;
            }
        }
        logger.warn("用户 {} 不在线，无法推送消息", userId);
        return false;
    }
    
    /**
     * 获取在线用户数量
     */
    public static int getOnlineCount() {
        return ONLINE_COUNT.get();
    }
    
    /**
     * 获取指定用户的WebSocket会话
     */
    public static Session getSession(Long userId) {
        return SESSION_MAP.get(userId);
    }
    
    /**
     * 广播消息给所有在线用户
     */
    public static boolean broadcastMessage(String messageContent) {
        boolean allSent = true;
        for (Session session : SESSION_MAP.values()) {
            if (session != null && session.isOpen()) {
                try {
                    session.getBasicRemote().sendText(messageContent);
                    logger.info("向用户会话 {} 广播消息成功", session.getId());
                } catch (IOException e) {
                    logger.error("向用户会话 {} 广播消息失败", session.getId(), e);
                    allSent = false;
                }
            }
        }
        return allSent;
    }
    
    /**
     * 广播紧急通知给所有在线用户
     */
    public static boolean broadcastEmergencyNotification(String notificationContent) {
        try {
            Message emergencyMessage = new Message();
            emergencyMessage.setType(Message.TYPE_EMERGENCY);
            emergencyMessage.setTitle("紧急通知");
            emergencyMessage.setContent(notificationContent);
            emergencyMessage.setImportant(true);
            emergencyMessage.setCreateTime(new java.util.Date());
            String messageJson = OBJECT_MAPPER.writeValueAsString(emergencyMessage);
            return broadcastMessage(messageJson);
        } catch (Exception e) {
            logger.error("创建紧急通知消息失败", e);
            return false;
        }
    }
}