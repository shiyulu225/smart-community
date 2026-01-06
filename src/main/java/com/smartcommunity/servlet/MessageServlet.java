package com.smartcommunity.servlet;

import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.model.Message;
import com.smartcommunity.service.MessageService;
import com.smartcommunity.service.impl.MessageServiceImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.annotation.WebServlet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.StringReader;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 消息通知模块的Servlet，提供RESTful API接口
 */
@WebServlet(name = "MessageServlet", urlPatterns = "/api/messages/*")
public class MessageServlet extends BaseServlet {
    private static final Logger logger = LogManager.getLogger(MessageServlet.class);
    private MessageService messageService = new MessageServiceImpl();

    /**
     * 发布紧急通知
     * POST /api/messages/emergency
     */
    private void publishEmergencyNotification(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 读取并日志请求体
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = request.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
            logger.info("紧急通知请求体: {}", sb.toString());
            
            // 重置请求体以便重新读取
            final String requestBody = sb.toString();
            request = new javax.servlet.http.HttpServletRequestWrapper(request) {
                @Override
                public BufferedReader getReader() throws IOException {
                    return new BufferedReader(new StringReader(requestBody));
                }
            };
            
            Map<String, String> notificationInfo = parseRequestBody(request, Map.class);
            String title = notificationInfo.get("title");
            String content = notificationInfo.get("content");
            
            if (title == null || title.trim().isEmpty()) {
                badRequest(response, "通知标题不能为空");
                return;
            }
            
            if (content == null || content.trim().isEmpty()) {
                badRequest(response, "通知内容不能为空");
                return;
            }
            
            int count = messageService.sendEmergencyNotification(title, content);
            logger.info("紧急通知发布成功，通知数量: {}", count);
            
            success(response, ApiResponse.success("紧急通知发布成功", count));
        } catch (SQLException e) {
            logger.error("发布紧急通知失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("发布紧急通知异常: " + e.getMessage(), e);
            error(response, "发布失败，请稍后重试");
        }
    }

    /**
     * 获取用户消息列表
     * GET /api/messages
     */
    private void getUserMessages(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getIdFromPath(request);
            if (userId == null) {
                badRequest(response, "无效的用户ID");
                return;
            }
            
            String statusStr = request.getParameter("status");
            String typeStr = request.getParameter("type");
            String pageNumStr = request.getParameter("pageNum");
            String pageSizeStr = request.getParameter("pageSize");
            
            Integer status = statusStr != null ? Integer.parseInt(statusStr) : null;
            Integer type = typeStr != null ? Integer.parseInt(typeStr) : null;
            Integer pageNum = pageNumStr != null ? Integer.parseInt(pageNumStr) : 1;
            Integer pageSize = pageSizeStr != null ? Integer.parseInt(pageSizeStr) : 10;
            
            java.util.List<Message> messages = messageService.getMessagesByReceiverId(userId, status, type, pageNum, pageSize);
            success(response, ApiResponse.success(messages));
        } catch (SQLException e) {
            logger.error("获取用户消息列表失败: " + e.getMessage(), e);
            error(response, "获取失败");
        }
    }

    /**
     * 获取未读消息数量
     * GET /api/messages/unread-count
     */
    private void getUnreadCount(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getIdFromPath(request);
            if (userId == null) {
                badRequest(response, "无效的用户ID");
                return;
            }
            
            int count = messageService.getUnreadMessageCount(userId);
            success(response, ApiResponse.success(count));
        } catch (SQLException e) {
            logger.error("获取未读消息数量失败: " + e.getMessage(), e);
            error(response, "获取失败");
        }
    }

    /**
     * 标记消息为已读
     * PUT /api/messages/read
     */
    private void markAsRead(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        try {
            Long userId = getIdFromPath(request);
            if (userId == null) {
                badRequest(response, "无效的用户ID");
                return;
            }
            
            Map<String, Object> params = parseRequestBody(request, Map.class);
            java.util.List<Long> messageIds = (java.util.List<Long>) params.get("messageIds");
            
            int count = messageService.markMessageAsRead(userId, messageIds);
            success(response, ApiResponse.success("标记成功", count));
        } catch (SQLException e) {
            logger.error("标记消息为已读失败: " + e.getMessage(), e);
            error(response, "标记失败");
        }
    }
    
    /**
     * 发布公告
     * POST /api/messages/announcement
     */
    private void publishAnnouncement(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 读取并日志请求体
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = request.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
            logger.info("公告发布请求体: {}", sb.toString());
            
            // 直接解析已读取的请求体
            final String requestBody = sb.toString();
            Map<String, Object> announcementInfo;
            if (requestBody == null || requestBody.trim().isEmpty()) {
                announcementInfo = objectMapper.readValue("{}", Map.class);
            } else {
                announcementInfo = objectMapper.readValue(requestBody, Map.class);
            }
            
            String title = (String) announcementInfo.get("title");
            String content = (String) announcementInfo.get("content");
            String status = (String) announcementInfo.get("status");
            
            // 验证必填字段
            if (title == null || title.trim().isEmpty()) {
                badRequest(response, "公告标题不能为空");
                return;
            }
            
            if (content == null || content.trim().isEmpty()) {
                badRequest(response, "公告内容不能为空");
                return;
            }
            
            // 获取当前登录用户ID
            Long currentUserId = getCurrentUserId(request);
            if (currentUserId == null) {
                unauthorized(response, "用户未登录");
                return;
            }
            
            // 发布系统公告
            boolean important = "active".equals(status); // 已发布的公告设为重要
            int count = messageService.sendSystemMessage(currentUserId, title, content, important);
            logger.info("公告发布成功，发送者ID: {}, 通知数量: {}", currentUserId, count);
            
            success(response, ApiResponse.success("公告发布成功", count));
        } catch (SQLException e) {
            logger.error("发布公告失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("发布公告异常: " + e.getMessage(), e);
            error(response, "发布失败，请稍后重试");
        }
    }
    
    /**
     * 测试添加公告（仅用于调试）
     * GET /api/messages/announcement/test-add
     */
    private void testAddAnnouncement(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 获取当前登录用户ID
            Long currentUserId = getCurrentUserId(request);
            if (currentUserId == null) {
                currentUserId = 1L; // 默认使用管理员ID
            }
            
            logger.info("测试添加公告 - 当前用户ID: {}", currentUserId);
            
            // 创建系统公告，为所有用户生成消息
            String title = "测试公告 - " + new Date();
            String content = "这是测试公告内容";
            boolean important = true;
            
            // 调用sendSystemMessage方法为所有用户创建系统公告
            int count = messageService.sendSystemMessage(currentUserId, title, content, important);
            
            logger.info("测试添加公告成功，为 {} 个用户创建了公告", count);
            success(response, ApiResponse.success("测试公告添加成功", count));
        } catch (SQLException e) {
            logger.error("测试添加公告失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("测试添加公告异常: " + e.getMessage(), e);
            error(response, "测试公告添加失败");
        }
    }
    
    /**
     * 获取公告列表
     * GET /api/messages/announcement
     */
    private void getAnnouncements(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 获取查询参数
            String status = request.getParameter("status");
            String title = request.getParameter("title");
            String date = request.getParameter("date");
            String pageNumStr = request.getParameter("pageNum");
            String pageSizeStr = request.getParameter("pageSize");
            
            // 解析分页参数
            Integer pageNum = 1;
            Integer pageSize = 10;
            
            try {
                if (pageNumStr != null && !pageNumStr.isEmpty()) {
                    pageNum = Integer.parseInt(pageNumStr);
                }
                if (pageSizeStr != null && !pageSizeStr.isEmpty()) {
                    pageSize = Integer.parseInt(pageSizeStr);
                }
            } catch (NumberFormatException e) {
                logger.error("分页参数格式错误: pageNum={}, pageSize={}", pageNumStr, pageSizeStr, e);
                badRequest(response, "分页参数格式错误");
                return;
            }
            
            // 解析状态参数（支持字符串和数字格式）
            Integer statusInt = null;
            if (status != null && !status.isEmpty()) {
                if ("active".equals(status)) {
                    statusInt = Message.STATUS_READ; // 已发布对应已读状态
                } else if ("inactive".equals(status)) {
                    statusInt = Message.STATUS_UNREAD; // 未发布对应未读状态
                } else {
                    try {
                        statusInt = Integer.parseInt(status);
                    } catch (NumberFormatException e) {
                        logger.error("状态参数格式错误: {}", status, e);
                        badRequest(response, "状态参数格式错误");
                        return;
                    }
                }
            }
            
            logger.info("获取公告列表 - 查询参数: status={}, title={}, date={}, pageNum={}, pageSize={}", 
                        statusInt, title, date, pageNum, pageSize);
            
            // 获取当前登录用户ID（用于权限验证）
            Long currentUserId = getCurrentUserId(request);
            if (currentUserId == null) {
                unauthorized(response, "用户未登录");
                return;
            }
            
            logger.info("获取公告列表 - 当前登录用户ID: {}", currentUserId);
            
            // 使用新的专门方法获取系统公告列表
            List<Message> announcements = messageService.getSystemAnnouncements(statusInt, pageNum, pageSize);
            
            logger.info("获取公告列表 - 总公告数量: {}", announcements.size());
            if (announcements.isEmpty()) {
                logger.info("获取公告列表 - 没有找到公告");
            } else {
                // 打印第一条公告的详细信息
                Message firstAnnouncement = announcements.get(0);
                logger.info("获取公告列表 - 第一条公告信息: id={}, title={}, type={}, status={}, createTime={}",
                           firstAnnouncement.getId(), firstAnnouncement.getTitle(), firstAnnouncement.getType(),
                           firstAnnouncement.getStatus(), firstAnnouncement.getCreateTime());
            }
            
            // 返回成功响应
            success(response, ApiResponse.success(announcements));
        } catch (NumberFormatException e) {
            logger.error("参数格式错误: " + e.getMessage(), e);
            badRequest(response, "参数格式错误");
        } catch (SQLException e) {
            logger.error("获取公告列表失败: " + e.getMessage(), e);
            error(response, "获取失败，请稍后重试");
        } catch (Exception e) {
            logger.error("获取公告列表异常: " + e.getMessage(), e);
            error(response, "获取失败，请稍后重试");
        }
    }

    /**
     * 获取公告详情
     * GET /api/messages/announcement/{id}
     */
    private void getAnnouncementDetail(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String requestURI = request.getRequestURI();
            String pathInfo = request.getPathInfo();
            logger.info("获取公告详情 - 请求URI: {}, PathInfo: {}", requestURI, pathInfo);
            
            // 从请求URI中提取公告ID
            Long messageId = null;
            if (requestURI != null && requestURI.contains("/api/messages/announcement/")) {
                String[] parts = requestURI.split("/api/messages/announcement/");
                if (parts.length > 1) {
                    String idStr = parts[1].split("/")[0]; // 取第一部分作为ID
                    try {
                        messageId = Long.parseLong(idStr);
                    } catch (NumberFormatException e) {
                        logger.error("解析公告ID失败: " + idStr, e);
                    }
                }
            }
            
            logger.info("获取公告详情 - 解析的ID: {}", messageId);
            
            if (messageId == null) {
                badRequest(response, "无效的公告ID");
                return;
            }

            logger.info("获取公告详情 - 公告ID: {}", messageId);

            Long currentUserId = getCurrentUserId(request);
            if (currentUserId == null) {
                unauthorized(response, "用户未登录");
                return;
            }

            Message message = messageService.getMessageById(messageId, currentUserId);
            if (message == null) {
                badRequest(response, "公告不存在或无权访问");
                return;
            }

            logger.info("获取公告详情成功 - 标题: {}, 类型: {}, 状态: {}", 
                       message.getTitle(), message.getType(), message.getStatus());

            success(response, ApiResponse.success(message));
        } catch (SQLException e) {
            logger.error("获取公告详情失败: " + e.getMessage(), e);
            error(response, "获取失败，请稍后重试");
        } catch (Exception e) {
            logger.error("获取公告详情异常: " + e.getMessage(), e);
            error(response, "获取失败，请稍后重试");
        }
    }
}
