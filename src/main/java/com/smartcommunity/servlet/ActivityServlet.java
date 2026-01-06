package com.smartcommunity.servlet;

import com.smartcommunity.model.Activity;
import com.smartcommunity.model.ActivityPhoto;
import com.smartcommunity.model.ActivityReview;
import com.smartcommunity.model.ActivitySign;
import com.smartcommunity.service.ActivityService;
import com.smartcommunity.service.impl.ActivityServiceImpl;
import com.smartcommunity.dao.ActivityDAO;
import com.smartcommunity.dao.ActivityPhotoDAO;
import com.smartcommunity.dao.ActivityReviewDAO;
import com.smartcommunity.dao.ActivitySignDAO;
import com.smartcommunity.dao.UserDAO;
import com.smartcommunity.dao.impl.ActivityDAOImpl;
import com.smartcommunity.dao.impl.ActivityPhotoDAOImpl;
import com.smartcommunity.dao.impl.ActivityReviewDAOImpl;
import com.smartcommunity.dao.impl.ActivitySignDAOImpl;
import com.smartcommunity.dao.impl.UserDAOImpl;
import com.smartcommunity.utils.QRCodeUtil;
import com.smartcommunity.utils.CacheUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.Date;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 活动模块的Servlet，提供RESTful API接口
 */
@WebServlet(name = "ActivityServlet", urlPatterns = "/api/activities/*")
public class ActivityServlet extends BaseServlet {
    private static final Logger logger = LogManager.getLogger(ActivityServlet.class);
    private ActivityService activityService;

    @Override
    public void init() throws javax.servlet.ServletException {
        super.init();
        // 初始化DAO和Service
        ActivityDAO activityDAO = new ActivityDAOImpl();
        ActivitySignDAO activitySignDAO = new ActivitySignDAOImpl();
        ActivityPhotoDAO activityPhotoDAO = new ActivityPhotoDAOImpl();
        ActivityReviewDAO activityReviewDAO = new ActivityReviewDAOImpl();
        UserDAO userDAO = new UserDAOImpl();
        activityService = new ActivityServiceImpl(activityDAO, activitySignDAO, activityPhotoDAO, activityReviewDAO, userDAO);
        logger.info("ActivityServlet初始化完成");
    }

    /**
     * 发布活动
     * POST /api/activities
     */
    private void publishActivity(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }

            // 解析请求体
            Activity activity = parseRequestBody(request, Activity.class);
            if (activity == null) {
                badRequest(response, "活动信息不能为空");
                return;
            }

            // 默认创建者类型为居民
            Integer creatorType = Activity.CREATOR_TYPE_RESIDENT;
            // 测试环境下，如果用户ID为1，假设为物业
            if (userId.equals(1L)) {
                creatorType = Activity.CREATOR_TYPE_PROPERTY;
            }

            // 发布活动
            Long activityId = activityService.publishActivity(activity, userId, creatorType);
            if (activityId != null && activityId > 0) {
                success(response, activityId);
            } else {
                badRequest(response, "活动发布失败");
            }
        } catch (SQLException e) {
            logger.error("发布活动失败: " + e.getMessage(), e);
            error(response, "发布活动失败，请稍后重试");
        } catch (Exception e) {
            logger.error("发布活动异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 获取活动列表
     * GET /api/activities
     */
    private void getActivities(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 获取查询参数
            Integer status = null;
            String statusParam = request.getParameter("status");
            if (statusParam != null && !statusParam.trim().isEmpty()) {
                status = Integer.parseInt(statusParam.trim());
            }
            
            // 处理分页参数，优先支持pageNum和pageSize（前端使用），兼容limit和offset（后端使用）
            Integer pageNum = null;
            String pageNumParam = request.getParameter("pageNum");
            if (pageNumParam != null && !pageNumParam.trim().isEmpty()) {
                pageNum = Integer.parseInt(pageNumParam.trim());
            }
            
            Integer pageSize = null;
            String pageSizeParam = request.getParameter("pageSize");
            if (pageSizeParam != null && !pageSizeParam.trim().isEmpty()) {
                pageSize = Integer.parseInt(pageSizeParam.trim());
            }
            
            Integer limit;
            Integer offset;
            
            if (pageNum != null && pageSize != null) {
                // 使用pageNum和pageSize计算limit和offset
                limit = pageSize;
                offset = (pageNum - 1) * pageSize;
            } else {
                // 兼容原有参数
                String limitParam = request.getParameter("limit");
                limit = (limitParam != null && !limitParam.trim().isEmpty()) ? Integer.parseInt(limitParam.trim()) : 10;
                
                String offsetParam = request.getParameter("offset");
                offset = (offsetParam != null && !offsetParam.trim().isEmpty()) ? Integer.parseInt(offsetParam.trim()) : 0;
            }

            // 清除缓存，解决缓存返回错误格式数据的问题
            CacheUtil.clear();
            logger.info("缓存已清除");
            
            // 尝试从缓存获取活动列表
            List<Activity> activities = (List<Activity>) com.smartcommunity.utils.CacheUtil.getActivityList(status, limit, offset);
            
            if (activities == null) {
                // 缓存未命中，从数据库获取
                logger.info("活动列表缓存未命中，从数据库获取");
                activities = activityService.getActivityList(status, limit, offset);
                // 将活动列表存入缓存
                com.smartcommunity.utils.CacheUtil.putActivityList(status, limit, offset, activities);
            } else {
                logger.info("活动列表缓存命中，直接返回缓存数据");
            }
            
            // 确保返回空列表而不是null，避免前端处理错误
            if (activities == null) {
                activities = new ArrayList<>();
            }
            
            // 记录activities的类型和大小，用于调试
            logger.info("返回的活动列表类型: " + activities.getClass().getName() + ", 大小: " + activities.size());
            success(response, activities);
        } catch (SQLException e) {
            logger.error("获取活动列表失败: " + e.getMessage(), e);
            error(response, "获取活动列表失败，请稍后重试");
        } catch (Exception e) {
            logger.error("获取活动列表异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 获取活动详情
     * GET /api/activities/{id}
     */
    private void getActivityById(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long activityId = getIdFromPath(request);
            if (activityId == null) {
                badRequest(response, "无效的活动ID");
                return;
            }

            Activity activity = activityService.getActivityById(activityId);
            if (activity == null) {
                notFound(response, "活动不存在");
                return;
            }

            success(response, activity);
        } catch (SQLException e) {
            logger.error("获取活动详情失败: " + e.getMessage(), e);
            error(response, "获取活动详情失败，请稍后重试");
        } catch (Exception e) {
            logger.error("获取活动详情异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 报名参加活动
     * POST /api/activities/{id}/sign
     */
    private void signUpActivity(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }

            Long activityId = getIdFromPath(request);
            if (activityId == null) {
                badRequest(response, "无效的活动ID");
                return;
            }

            boolean success = activityService.signUpActivity(activityId, userId);
            if (success) {
                // 获取最新的活动信息，包括当前报名人数
                Activity activity = activityService.getActivityById(activityId);
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("currentParticipants", activity.getCurrentParticipants());
                success(response, result);
            } else {
                badRequest(response, "报名失败，可能已报名或活动人数已满");
            }
        } catch (SQLException e) {
            logger.error("报名活动失败: " + e.getMessage(), e);
            error(response, "报名活动失败，请稍后重试");
        } catch (Exception e) {
            logger.error("报名活动异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 取消报名
     * DELETE /api/activities/{id}/sign
     */
    private void cancelSignUp(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }

            Long activityId = getIdFromPath(request);
            if (activityId == null) {
                badRequest(response, "无效的活动ID");
                return;
            }

            boolean success = activityService.cancelSignUp(activityId, userId);
            if (success) {
                // 获取最新的活动信息，包括当前报名人数
                Activity activity = activityService.getActivityById(activityId);
                Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("currentParticipants", activity.getCurrentParticipants());
                success(response, result);
            } else {
                badRequest(response, "取消报名失败");
            }
        } catch (SQLException e) {
            logger.error("取消报名失败: " + e.getMessage(), e);
            error(response, "取消报名失败，请稍后重试");
        } catch (Exception e) {
            logger.error("取消报名异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 获取用户报名状态
     * GET /api/activities/{id}/sign
     */
    private void getSignStatus(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }

            Long activityId = getIdFromPath(request);
            if (activityId == null) {
                badRequest(response, "无效的活动ID");
                return;
            }

            boolean hasSigned = activityService.checkUserSignUp(activityId, userId);
            Map<String, Object> result = new HashMap<>();
            result.put("hasSigned", hasSigned);
            success(response, result);
        } catch (SQLException e) {
            logger.error("获取报名状态失败: " + e.getMessage(), e);
            error(response, "获取报名状态失败，请稍后重试");
        } catch (Exception e) {
            logger.error("获取报名状态异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 生成活动签到二维码
     * GET /api/activities/{id}/qrcode
     */
    private void generateActivityQRCode(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long activityId = getIdFromPath(request);
            if (activityId == null) {
                badRequest(response, "无效的活动ID");
                return;
            }

            // 验证活动是否存在
            Activity activity = activityService.getActivityById(activityId);
            if (activity == null) {
                notFound(response, "活动不存在");
                return;
            }

            // 构建签到URL
            String baseUrl = "http://" + request.getServerName() + ":" + request.getServerPort() + request.getContextPath();
            String signUrl = baseUrl + "/api/activities/" + activityId + "/sign-check";

            // 生成二维码
            byte[] qrCodeBytes = QRCodeUtil.generateQRCode(signUrl);

            // 设置响应头
            response.setContentType("image/png");
            response.setContentLength(qrCodeBytes.length);

            // 输出二维码
            response.getOutputStream().write(qrCodeBytes);
            response.getOutputStream().flush();
        } catch (SQLException e) {
            logger.error("生成二维码失败: " + e.getMessage(), e);
            error(response, "生成二维码失败，请稍后重试");
        } catch (Exception e) {
            logger.error("生成二维码异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 活动签到验证
     * POST /api/activities/{id}/sign-check
     */
    private void signCheck(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }

            Long activityId = getIdFromPath(request);
            if (activityId == null) {
                badRequest(response, "无效的活动ID");
                return;
            }

            // 验证活动有效性
            Activity activity = activityService.getActivityById(activityId);
            if (activity == null) {
                badRequest(response, "活动不存在");
                return;
            }

            // 检查活动状态
            if (activity.getStatus() == null || !activity.getStatus().equals(Activity.STATUS_PUBLISHED)) {
                badRequest(response, "活动未发布或已关闭");
                return;
            }

            // 检查活动时间
            Date now = new Date();
            if (activity.getStartTime() == null || now.before(activity.getStartTime())) {
                badRequest(response, "活动尚未开始，无法签到");
                return;
            }

            if (activity.getEndTime() != null && now.after(activity.getEndTime())) {
                badRequest(response, "活动已结束，无法签到");
                return;
            }

            // 检查用户是否已报名
            boolean hasSignedUp = activityService.checkUserSignUp(activityId, userId);
            if (!hasSignedUp) {
                badRequest(response, "您尚未报名该活动，无法签到");
                return;
            }

            // 检查用户是否已签到
            ActivitySign activitySign = activityService.getActivitySign(activityId, userId);
            if (activitySign != null && activitySign.getCheckinTime() != null) {
                badRequest(response, "您已签到该活动");
                return;
            }

            // 执行签到
            boolean success = activityService.signIn(activityId, userId);
            if (success) {
                success(response, "签到成功");
            } else {
                badRequest(response, "签到失败，请稍后重试");
            }
        } catch (SQLException e) {
            logger.error("签到验证失败: " + e.getMessage(), e);
            error(response, "签到验证失败，请稍后重试");
        } catch (Exception e) {
            logger.error("签到验证异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 生成活动签到二维码
     * GET /api/activities/{id}/qrcode
     */
    private void generateQRCode(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long activityId = getIdFromPath(request);
            if (activityId == null) {
                badRequest(response, "无效的活动ID");
                return;
            }

            // 验证活动是否存在
            Activity activity = activityService.getActivityById(activityId);
            if (activity == null) {
                badRequest(response, "活动不存在");
                return;
            }

            // 获取基础URL
            String scheme = request.getScheme();
            String serverName = request.getServerName();
            int serverPort = request.getServerPort();
            String contextPath = request.getContextPath();
            String baseUrl = scheme + "://" + serverName + ":" + serverPort + contextPath;

            // 生成二维码图片
            byte[] qrCodeImage = QRCodeUtil.generateActivityQRCode(activityId, baseUrl);

            // 设置响应类型
            response.setContentType("image/png");
            response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            response.setHeader("Pragma", "no-cache");
            response.setHeader("Expires", "0");

            // 输出二维码图片
            try (OutputStream outputStream = response.getOutputStream()) {
                outputStream.write(qrCodeImage);
                outputStream.flush();
            }

            logger.info("生成活动二维码成功，活动ID: {}", activityId);
        } catch (Exception e) {
            logger.error("生成二维码异常: " + e.getMessage(), e);
            error(response, "生成二维码失败");
        }
    }

    /**
     * 上传活动照片
     * POST /api/activities/{id}/photos
     */
    private void uploadActivityPhoto(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }

            Long activityId = getIdFromPath(request);
            if (activityId == null) {
                badRequest(response, "无效的活动ID");
                return;
            }

            // 解析请求体
            ActivityPhoto photo = parseRequestBody(request, ActivityPhoto.class);
            if (photo == null || photo.getPhotoUrl() == null || photo.getPhotoUrl().trim().isEmpty()) {
                badRequest(response, "照片URL不能为空");
                return;
            }

            // 验证用户是否有权限上传照片（物业或活动创建者）
            Activity activity = activityService.getActivityById(activityId);
            if (activity == null) {
                notFound(response, "活动不存在");
                return;
            }

            boolean isProperty = userId.equals(1L) || (activity.getCreatorId() != null && activity.getCreatorId().equals(userId) && activity.getCreatorType() != null && activity.getCreatorType().equals(Activity.CREATOR_TYPE_PROPERTY));
            if (!isProperty) {
                forbidden(response, "只有物业或活动创建者可以上传照片");
                return;
            }

            // 上传照片
            Long photoId = activityService.uploadActivityPhoto(activityId, photo.getPhotoUrl(), photo.getDescription(), userId);
            if (photoId != null && photoId > 0) {
                success(response, photoId);
            } else {
                badRequest(response, "照片上传失败");
            }
        } catch (SQLException e) {
            logger.error("上传活动照片失败: " + e.getMessage(), e);
            error(response, "上传活动照片失败，请稍后重试");
        } catch (Exception e) {
            logger.error("上传活动照片异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 获取活动照片列表
     * GET /api/activities/{id}/photos
     */
    private void getActivityPhotos(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long activityId = getIdFromPath(request);
            if (activityId == null) {
                badRequest(response, "无效的活动ID");
                return;
            }

            // 获取查询参数
            Integer limit = request.getParameter("limit") != null ? Integer.parseInt(request.getParameter("limit")) : 10;
            Integer offset = request.getParameter("offset") != null ? Integer.parseInt(request.getParameter("offset")) : 0;

            // 获取照片列表
            List<ActivityPhoto> photos = activityService.getActivityPhotos(activityId, limit, offset);
            success(response, photos);
        } catch (SQLException e) {
            logger.error("获取活动照片列表失败: " + e.getMessage(), e);
            error(response, "获取活动照片列表失败，请稍后重试");
        } catch (Exception e) {
            logger.error("获取活动照片列表异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 删除活动照片
     * DELETE /api/photos/{id}
     */
    private void deleteActivityPhoto(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }

            Long photoId = getIdFromPath(request);
            if (photoId == null) {
                badRequest(response, "无效的照片ID");
                return;
            }

            // 删除照片
            boolean success = activityService.deleteActivityPhoto(photoId, userId);
            if (success) {
                success(response, "照片删除成功");
            } else {
                badRequest(response, "照片删除失败，可能您没有权限或照片不存在");
            }
        } catch (SQLException e) {
            logger.error("删除活动照片失败: " + e.getMessage(), e);
            error(response, "删除活动照片失败，请稍后重试");
        } catch (Exception e) {
            logger.error("删除活动照片异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 提交活动评价
     * POST /api/activities/{id}/reviews
     */
    private void addActivityReview(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                unauthorized(response, "用户未登录");
                return;
            }

            Long activityId = getIdFromPath(request);
            if (activityId == null) {
                badRequest(response, "无效的活动ID");
                return;
            }

            // 解析请求体
            ActivityReview review = parseRequestBody(request, ActivityReview.class);
            if (review == null || review.getRating() == null) {
                badRequest(response, "评价信息不完整");
                return;
            }

            // 验证评分范围
            if (review.getRating() < 1 || review.getRating() > 5) {
                badRequest(response, "评分必须在1-5之间");
                return;
            }

            // 检查用户是否可以评价（只有参加过活动的用户可以评价）
            boolean canReview = activityService.canUserReview(activityId, userId);
            if (!canReview) {
                forbidden(response, "只有参加过活动的用户可以评价");
                return;
            }

            // 提交评价
            Long reviewId = activityService.addActivityReview(activityId, userId, review.getRating(), review.getComment());
            if (reviewId != null && reviewId > 0) {
                success(response, reviewId);
            } else {
                badRequest(response, "评价提交失败");
            }
        } catch (SQLException e) {
            logger.error("提交活动评价失败: " + e.getMessage(), e);
            error(response, "提交活动评价失败，请稍后重试");
        } catch (Exception e) {
            logger.error("提交活动评价异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 获取活动评价列表
     * GET /api/activities/{id}/reviews
     */
    private void getActivityReviews(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long activityId = getIdFromPath(request);
            if (activityId == null) {
                badRequest(response, "无效的活动ID");
                return;
            }

            // 获取查询参数
            Integer limit = request.getParameter("limit") != null ? Integer.parseInt(request.getParameter("limit")) : 10;
            Integer offset = request.getParameter("offset") != null ? Integer.parseInt(request.getParameter("offset")) : 0;

            // 获取评价列表
            List<ActivityReview> reviews = activityService.getActivityReviews(activityId, limit, offset);
            success(response, reviews);
        } catch (SQLException e) {
            logger.error("获取活动评价列表失败: " + e.getMessage(), e);
            error(response, "获取活动评价列表失败，请稍后重试");
        } catch (Exception e) {
            logger.error("获取活动评价列表异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 获取活动平均评分
     * GET /api/activities/{id}/rating
     */
    private void getActivityAverageRating(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long activityId = getIdFromPath(request);
            if (activityId == null) {
                badRequest(response, "无效的活动ID");
                return;
            }

            // 获取平均评分
            double averageRating = activityService.getActivityAverageRating(activityId);
            Map<String, Object> result = new HashMap<>();
            result.put("averageRating", averageRating);
            success(response, result);
        } catch (SQLException e) {
            logger.error("获取活动平均评分失败: " + e.getMessage(), e);
            error(response, "获取活动平均评分失败，请稍后重试");
        } catch (Exception e) {
            logger.error("获取活动平均评分异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 获取活动签到记录
     * GET /api/activities/{id}/checkin/log
     */
    private void getActivityCheckinLog(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Long activityId = getIdFromPath(request);
            if (activityId == null) {
                badRequest(response, "无效的活动ID");
                return;
            }

            // 获取签到记录
            List<ActivitySign> checkinRecords = activityService.getActivityCheckinRecords(activityId);
            
            // 构建返回数据，包含用户信息
            List<Map<String, Object>> result = new ArrayList<>();
            for (ActivitySign sign : checkinRecords) {
                Map<String, Object> record = new HashMap<>();
                record.put("id", sign.getId());
                record.put("userId", sign.getUserId());
                record.put("userName", getUserName(sign.getUserId()));
                record.put("checkinTime", sign.getCheckinTime());
                result.add(record);
            }
            
            success(response, result);
        } catch (SQLException e) {
            logger.error("获取活动签到记录失败: " + e.getMessage(), e);
            error(response, "获取活动签到记录失败，请稍后重试");
        } catch (Exception e) {
            logger.error("获取活动签到记录异常: " + e.getMessage(), e);
            error(response, "服务器内部错误");
        }
    }

    /**
     * 根据用户ID获取用户名
     * @param userId 用户ID
     * @return 用户名
     */
    private String getUserName(Long userId) {
        try {
            Object result = CacheUtil.get("user:" + userId, () -> {
                try {
                    return activityService.getUserNameById(userId);
                } catch (Exception e) {
                    logger.error("获取用户名失败: " + e.getMessage(), e);
                    return "未知用户";
                }
            });
            return result != null ? result.toString() : "未知用户";
        } catch (Exception e) {
            logger.error("获取用户名失败: " + e.getMessage(), e);
            return "未知用户";
        }
    }
}
