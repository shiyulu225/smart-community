package com.smartcommunity.servlet;

import com.smartcommunity.model.Visitor;
import com.smartcommunity.service.VisitorService;
import com.smartcommunity.service.impl.VisitorServiceImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 访客模块的Servlet，提供RESTful API接口
 */
@WebServlet(name = "VisitorServlet", urlPatterns = "/api/visitors/*")
public class VisitorServlet extends BaseServlet {
    private static final Logger logger = LogManager.getLogger(VisitorServlet.class);
    private VisitorService visitorService = new VisitorServiceImpl();
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * 获取所有访客记录
     * GET /api/visitors
     */
    private void getAllVisitors(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 获取分页参数
            int pageNum = request.getParameter("pageNum") != null ? Integer.parseInt(request.getParameter("pageNum")) : 1;
            int pageSize = request.getParameter("pageSize") != null ? Integer.parseInt(request.getParameter("pageSize")) : 10;

            List<Visitor> visitors;
            if (pageNum > 0 && pageSize > 0) {
                visitors = visitorService.getVisitorsByPage(pageNum, pageSize);
            } else {
                visitors = visitorService.getAllVisitors();
            }

            success(response, visitors);
        } catch (NumberFormatException e) {
            badRequest(response, "无效的分页参数");
        } catch (SQLException e) {
            logger.error("获取所有访客记录失败: " + e.getMessage(), e);
            error(response, "获取所有访客记录失败，请稍后重试");
        }
    }

    /**
     * 根据ID获取访客记录
     * GET /api/visitors/{id}
     */
    private void getVisitorById(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long id = getIdFromPath(request);
            if (id == null) {
                badRequest(response, "无效的访客ID");
                return;
            }

            Visitor visitor = visitorService.getVisitorById(id);
            if (visitor == null) {
                notFound(response, "访客记录不存在");
                return;
            }

            success(response, visitor);
        } catch (SQLException e) {
            logger.error("获取访客记录详情失败: " + e.getMessage(), e);
            error(response, "获取访客记录详情失败，请稍后重试");
        }
    }

    /**
     * 根据居民ID获取访客记录
     * GET /api/visitors/resident?id={residentId}
     */
    private void getVisitorsByResidentId(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 获取居民ID参数
            String residentIdStr = request.getParameter("id");
            if (residentIdStr == null || residentIdStr.isEmpty()) {
                badRequest(response, "居民ID不能为空");
                return;
            }

            Long residentId = Long.parseLong(residentIdStr);

            // 获取时间范围参数（可选）
            Date startTime = null;
            Date endTime = null;
            String startTimeStr = request.getParameter("startTime");
            String endTimeStr = request.getParameter("endTime");

            if (startTimeStr != null && !startTimeStr.isEmpty()) {
                startTime = dateFormat.parse(startTimeStr);
            }

            if (endTimeStr != null && !endTimeStr.isEmpty()) {
                endTime = dateFormat.parse(endTimeStr);
            }

            List<Visitor> visitors;
            if (startTime != null && endTime != null) {
                visitors = visitorService.getVisitorsByResidentIdAndTimeRange(residentId, startTime, endTime);
            } else {
                visitors = visitorService.getVisitorsByResidentId(residentId);
            }

            success(response, visitors);
        } catch (NumberFormatException e) {
            badRequest(response, "无效的居民ID");
        } catch (ParseException e) {
            badRequest(response, "无效的时间格式，请使用yyyy-MM-dd HH:mm:ss格式");
        } catch (SQLException e) {
            logger.error("获取居民的访客记录失败: " + e.getMessage(), e);
            error(response, "获取居民的访客记录失败，请稍后重试");
        }
    }

    /**
     * 创建访客记录
     * POST /api/visitors
     */
    private void createVisitor(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            logger.info("开始处理创建访客记录请求");
            
            // 获取当前用户ID（作为居民ID）
            Long currentUserId = getCurrentUserId(request);
            logger.info("获取到当前用户ID: {}", currentUserId);
            
            if (currentUserId == null) {
                logger.warn("创建访客记录失败: 用户未登录");
                unauthorized(response, "用户未登录");
                return;
            }

            // 解析请求体
            Visitor visitor = parseRequestBody(request, Visitor.class);
            logger.info("解析请求体得到访客对象: {}", visitor);
            
            if (visitor == null) {
                logger.warn("创建访客记录失败: 请求参数无效");
                badRequest(response, "请求参数无效");
                return;
            }

            // 验证参数
            if (visitor.getName() == null || visitor.getName().isEmpty()) {
                logger.warn("创建访客记录失败: 访客姓名为空");
                badRequest(response, "访客姓名不能为空");
                return;
            }

            if (visitor.getPhone() == null || visitor.getPhone().isEmpty()) {
                logger.warn("创建访客记录失败: 访客手机号为空");
                badRequest(response, "访客手机号不能为空");
                return;
            }

            if (visitor.getResidentId() == null) {
                logger.warn("创建访客记录失败: 居民ID为空");
                badRequest(response, "居民ID不能为空");
                return;
            }

            // 设置创建者/更新者ID
            visitor.setCreatorId(currentUserId);
            visitor.setUpdaterId(currentUserId);
            logger.info("设置创建者/更新者ID为: {}", currentUserId);

            // 调用服务创建访客记录
            logger.info("调用VisitorService.addVisitor方法，参数: {}", visitor);
            boolean success = visitorService.addVisitor(visitor);
            
            if (success) {
                logger.info("访客记录创建成功: {}", visitor);
                this.success(response, "访客记录创建成功");
            } else {
                logger.error("访客记录创建失败，请稍后重试: {}", visitor);
                error(response, "访客记录创建失败，请稍后重试");
            }
        } catch (SQLException e) {
            logger.error("创建访客记录SQL异常: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("创建访客记录未知异常: " + e.getMessage(), e);
            error(response, "访客记录创建失败，请稍后重试");
        }
    }

    /**
     * 更新访客记录
     * PUT /api/visitors/{id}
     */
    private void updateVisitor(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 获取当前用户ID
            Long currentUserId = getCurrentUserId(request);
            if (currentUserId == null) {
                unauthorized(response, "用户未登录");
                return;
            }

            // 获取访客ID
            Long id = getIdFromPath(request);
            if (id == null) {
                badRequest(response, "无效的访客ID");
                return;
            }

            // 解析请求体
            Visitor visitor = parseRequestBody(request, Visitor.class);
            if (visitor == null) {
                badRequest(response, "请求参数无效");
                return;
            }

            // 设置ID和更新者ID
            visitor.setId(id);
            visitor.setUpdaterId(currentUserId);

            // 调用服务更新访客记录
            boolean success = visitorService.updateVisitor(visitor);
            if (success) {
                this.success(response, "访客记录更新成功");
            } else {
                notFound(response, "访客记录不存在");
            }
        } catch (SQLException e) {
            logger.error("更新访客记录失败: " + e.getMessage(), e);
            badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("更新访客记录异常: " + e.getMessage(), e);
            error(response, "访客记录更新失败，请稍后重试");
        }
    }

    /**
     * 删除访客记录
     * DELETE /api/visitors/{id}
     */
    private void deleteVisitor(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 获取访客ID
            Long id = getIdFromPath(request);
            if (id == null) {
                badRequest(response, "无效的访客ID");
                return;
            }

            // 调用服务删除访客记录
            boolean success = visitorService.deleteVisitorById(id);
            if (success) {
                this.success(response, "访客记录删除成功");
            } else {
                notFound(response, "访客记录不存在");
            }
        } catch (SQLException e) {
            logger.error("删除访客记录失败: " + e.getMessage(), e);
            error(response, "删除访客记录失败，请稍后重试");
        }
    }
}