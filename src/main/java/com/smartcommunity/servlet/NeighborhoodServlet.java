package com.smartcommunity.servlet;

import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.model.Comment;
import com.smartcommunity.model.Moment;
import com.smartcommunity.service.CommentService;
import com.smartcommunity.service.LikeService;
import com.smartcommunity.service.MomentService;
import com.smartcommunity.service.impl.CommentServiceImpl;
import com.smartcommunity.service.impl.LikeServiceImpl;
import com.smartcommunity.service.impl.MomentServiceImpl;
import com.smartcommunity.dao.impl.CommentDAOImpl;
import com.smartcommunity.dao.impl.LikeDAOImpl;
import com.smartcommunity.dao.impl.MomentDAOImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 邻里圈模块的Servlet，提供RESTful API接口
 */
// 使用web.xml配置，不再需要注解
// @WebServlet(name = "NeighborhoodServlet", urlPatterns = "/api/moments/*")
public class NeighborhoodServlet extends BaseServlet {
    private static final Logger logger = LogManager.getLogger(NeighborhoodServlet.class);
    private MomentService momentService = new MomentServiceImpl();
    private LikeService likeService = new LikeServiceImpl();
    private CommentService commentService = new CommentServiceImpl();

    /**
     * 获取动态列表（分页）
     * GET /api/moments
     */
    private void getMoments(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Integer pageNum = request.getParameter("pageNum") != null ? Integer.parseInt(request.getParameter("pageNum")) : 1;
            Integer pageSize = request.getParameter("pageSize") != null ? Integer.parseInt(request.getParameter("pageSize")) : 10;
            
            // 确保页码和每页大小为正数
            pageNum = pageNum < 1 ? 1 : pageNum;
            pageSize = pageSize < 1 ? 10 : pageSize;
            
            int start = (pageNum - 1) * pageSize;
            List<Moment> moments = momentService.getMomentList(start, pageSize);
            
            // 确保moments不为null
            if (moments == null) {
                moments = new ArrayList<>();
            }
            
            // 对于每个动态，检查当前用户是否已点赞
            Long userId = getCurrentUserId(request);
            for (Moment moment : moments) {
                if (userId != null) {
                    boolean isLiked = likeService.isLiked(userId, moment.getId());
                    moment.setIsLiked(isLiked);
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", moments);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            
            success(response, result);
        } catch (NumberFormatException e) {
            logger.error("参数格式错误: " + e.getMessage(), e);
            badRequest(response, "参数格式错误");
        }
    }

    /**
     * 获取单个动态详情
     * GET /api/moments/{id}
     */
    private void getMomentById(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long momentId = getIdFromPath(request);
            if (momentId == null) {
                badRequest(response, "无效的动态ID");
                return;
            }
            
            Moment moment = momentService.getMomentById(momentId);
            if (moment == null) {
                notFound(response, "动态不存在");
                return;
            }
            
            // 检查当前用户是否已点赞
            Long userId = getCurrentUserId(request);
            if (userId != null) {
                boolean isLiked = likeService.isLiked(userId, moment.getId());
                moment.setIsLiked(isLiked);
            }
            
            success(response, moment);
        } catch (Exception e) {
            logger.error("获取动态详情异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 创建动态
     * POST /api/moments
     */
    private void createMoment(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }
            
            Moment moment = parseRequestBody(request, Moment.class);
            moment.setUserId(userId);
            
            boolean success = momentService.createMoment(moment);
            if (success) {
                success(response, moment);
            } else {
                badRequest(response, "创建动态失败");
            }
        } catch (Exception e) {
            logger.error("创建动态异常: " + e.getMessage(), e);
            badRequest(response, "请求参数错误");
        }
    }

    /**
     * 删除动态
     * DELETE /api/moments/{id}
     */
    private void deleteMoment(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long momentId = getIdFromPath(request);
            Long userId = getCurrentUserId(request);
            if (momentId == null || userId == null) {
                badRequest(response, "无效的动态ID或用户ID");
                return;
            }
            
            Moment moment = momentService.getMomentById(momentId);
            if (moment == null) {
                notFound(response, "动态不存在");
                return;
            }
            
            // 验证用户权限
            if (!moment.getUserId().equals(userId)) {
                forbidden(response, "无权删除该动态");
                return;
            }
            
            boolean success = momentService.deleteMoment(momentId);
            if (success) {
                success(response, "删除动态成功");
            } else {
                badRequest(response, "删除动态失败");
            }
        } catch (Exception e) {
            logger.error("删除动态异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 点赞/取消点赞
     * POST /api/moments/like
     */
    private void toggleLike(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }
            
            Map<String, Object> requestBody = parseRequestBody(request, Map.class);
            Long momentId = ((Number) requestBody.get("momentId")).longValue();
            
            // 检查动态是否存在
            Moment moment = momentService.getMomentById(momentId);
            if (moment == null) {
                notFound(response, "动态不存在");
                return;
            }
            
            boolean isLiked = likeService.isLiked(userId, momentId);
            boolean success;
            
            if (isLiked) {
                // 取消点赞
                success = likeService.unlikeMoment(userId, momentId);
            } else {
                // 点赞
                success = likeService.likeMoment(userId, momentId);
            }
            
            if (success) {
                // 获取最新的点赞数和点赞状态
                long likeCount = likeService.getLikeCount(momentId);
                isLiked = !isLiked;
                
                Map<String, Object> result = new HashMap<>();
                result.put("isLiked", isLiked);
                result.put("likeCount", likeCount);
                
                success(response, result);
            } else {
                badRequest(response, "操作失败");
            }
        } catch (Exception e) {
            logger.error("点赞操作异常: " + e.getMessage(), e);
            badRequest(response, "请求参数错误");
        }
    }

    /**
     * 添加评论
     * POST /api/moments/comment
     */
    private void addComment(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }
            
            Comment comment = parseRequestBody(request, Comment.class);
            comment.setUserId(userId);
            
            // 检查动态是否存在
            Moment moment = momentService.getMomentById(comment.getMomentId());
            if (moment == null) {
                notFound(response, "动态不存在");
                return;
            }
            
            boolean success = commentService.addComment(comment);
            if (success) {
                // 获取最新的评论数
                long commentCount = commentService.getCommentCount(comment.getMomentId());
                
                Map<String, Object> result = new HashMap<>();
                result.put("comment", comment);
                result.put("commentCount", commentCount);
                
                success(response, result);
            } else {
                badRequest(response, "添加评论失败");
            }
        } catch (Exception e) {
            logger.error("添加评论异常: " + e.getMessage(), e);
            badRequest(response, "请求参数错误");
        }
    }

    /**
     * 获取评论列表
     * GET /api/moments/{id}/comments
     */
    private void getCommentsByMomentId(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long momentId = getIdFromPath(request);
            if (momentId == null) {
                badRequest(response, "无效的动态ID");
                return;
            }
            
            Integer pageNum = request.getParameter("pageNum") != null ? Integer.parseInt(request.getParameter("pageNum")) : 1;
            Integer pageSize = request.getParameter("pageSize") != null ? Integer.parseInt(request.getParameter("pageSize")) : 10;
            
            // 确保页码和每页大小为正数
            pageNum = pageNum < 1 ? 1 : pageNum;
            pageSize = pageSize < 1 ? 10 : pageSize;
            
            int start = (pageNum - 1) * pageSize;
            List<Comment> comments = commentService.getCommentsByMomentId(momentId, start, pageSize);
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", comments);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            
            success(response, result);
        } catch (NumberFormatException e) {
            logger.error("参数格式错误: " + e.getMessage(), e);
            badRequest(response, "参数格式错误");
        }
    }
}
