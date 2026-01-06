package com.smartcommunity.servlet;

import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.websocket.MessageWebSocket;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 紧急通知Servlet
 * 用于物业发布紧急通知并通过WebSocket推送给所有居民
 */
@WebServlet(name = "EmergencyNotificationServlet", urlPatterns = "/api/emergency-notifications/*")
public class EmergencyNotificationServlet extends BaseServlet {
    private static final Logger logger = LogManager.getLogger(EmergencyNotificationServlet.class);

    /**
     * 发布紧急通知
     */
    public void publish(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 从请求参数中获取通知内容
            String content = request.getParameter("content");
            if (content == null || content.trim().isEmpty()) {
                writeJson(response, ApiResponse.error(400, "通知内容不能为空"));
                return;
            }

            // 通过WebSocket广播紧急通知
            boolean success = MessageWebSocket.broadcastEmergencyNotification(content.trim());
            if (success) {
                logger.info("成功发布紧急通知: {}", content);
                writeJson(response, ApiResponse.success("紧急通知发布成功"));
            } else {
                logger.error("紧急通知发布失败: {}", content);
                writeJson(response, ApiResponse.error(500, "紧急通知发布失败"));
            }
        } catch (Exception e) {
            logger.error("处理紧急通知发布请求失败", e);
            writeJson(response, ApiResponse.error(500, "系统错误"));
        }
    }

    /**
     * 获取在线用户数量
     */
    public void getOnlineCount(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            int onlineCount = MessageWebSocket.getOnlineCount();
            writeJson(response, ApiResponse.success(onlineCount));
        } catch (Exception e) {
            logger.error("获取在线用户数量失败", e);
            writeJson(response, ApiResponse.error(500, "系统错误"));
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String method = getMethodName(request);
        try {
            if ("onlineCount".equals(method)) {
                getOnlineCount(request, response);
            } else {
                writeJson(response, ApiResponse.error(404, "请求路径不存在"));
            }
        } catch (Exception e) {
            logger.error("处理GET请求失败", e);
            writeJson(response, ApiResponse.error(500, "系统错误"));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String method = getMethodName(request);
        try {
            if ("publish".equals(method)) {
                publish(request, response);
            } else {
                writeJson(response, ApiResponse.error(404, "请求路径不存在"));
            }
        } catch (Exception e) {
            logger.error("处理POST请求失败", e);
            writeJson(response, ApiResponse.error(500, "系统错误"));
        }
    }

    /**
     * 从请求路径中获取方法名
     */
    private String getMethodName(HttpServletRequest request) {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || "/".equals(pathInfo)) {
            return ""; // 根路径
        }
        String[] parts = pathInfo.split("/");
        return parts.length > 1 ? parts[1] : "";
    }
}
