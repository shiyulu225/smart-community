package com.smartcommunity.service.impl;

import com.smartcommunity.dao.ActivityDAO;
import com.smartcommunity.dao.ActivityPhotoDAO;
import com.smartcommunity.dao.ActivityReviewDAO;
import com.smartcommunity.dao.ActivitySignDAO;
import com.smartcommunity.dao.UserDAO;
import com.smartcommunity.model.Activity;
import com.smartcommunity.model.ActivityPhoto;
import com.smartcommunity.model.ActivityReview;
import com.smartcommunity.model.ActivitySign;
import com.smartcommunity.model.User;
import com.smartcommunity.service.ActivityService;
import com.smartcommunity.utils.DBUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 活动服务实现类
 */
public class ActivityServiceImpl implements ActivityService {
    private static final Logger logger = LogManager.getLogger(ActivityServiceImpl.class);
    // 注入DAO
    private ActivityDAO activityDAO;
    private ActivitySignDAO activitySignDAO;
    private ActivityPhotoDAO activityPhotoDAO;
    private ActivityReviewDAO activityReviewDAO;
    private UserDAO userDAO;

    /**
     * 构造方法，注入DAO
     * @param activityDAO 活动DAO
     * @param activitySignDAO 活动报名DAO
     */
    public ActivityServiceImpl(ActivityDAO activityDAO, ActivitySignDAO activitySignDAO) {
        this.activityDAO = activityDAO;
        this.activitySignDAO = activitySignDAO;
    }

    /**
     * 构造方法，注入DAO（用于测试）
     * @param activityDAO 活动DAO
     * @param activitySignDAO 活动报名DAO
     * @param activityPhotoDAO 活动照片DAO
     * @param activityReviewDAO 活动评价DAO
     */
    public ActivityServiceImpl(ActivityDAO activityDAO, ActivitySignDAO activitySignDAO, 
                               ActivityPhotoDAO activityPhotoDAO, ActivityReviewDAO activityReviewDAO) {
        this.activityDAO = activityDAO;
        this.activitySignDAO = activitySignDAO;
        this.activityPhotoDAO = activityPhotoDAO;
        this.activityReviewDAO = activityReviewDAO;
    }

    /**
     * 构造方法，注入所有DAO
     * @param activityDAO 活动DAO
     * @param activitySignDAO 活动报名DAO
     * @param activityPhotoDAO 活动照片DAO
     * @param activityReviewDAO 活动评价DAO
     * @param userDAO 用户DAO
     */
    public ActivityServiceImpl(ActivityDAO activityDAO, ActivitySignDAO activitySignDAO, 
                               ActivityPhotoDAO activityPhotoDAO, ActivityReviewDAO activityReviewDAO, UserDAO userDAO) {
        this.activityDAO = activityDAO;
        this.activitySignDAO = activitySignDAO;
        this.activityPhotoDAO = activityPhotoDAO;
        this.activityReviewDAO = activityReviewDAO;
        this.userDAO = userDAO;
    }

    @Override
    public Long publishActivity(Activity activity, Long creatorId, Integer creatorType) throws SQLException {
        logger.debug("开始发布活动: activity={}, creatorId={}, creatorType={}", activity, creatorId, creatorType);
        Connection conn = null;
        try {
            logger.debug("获取数据库连接...");
            conn = DBUtil.getConnection();
            logger.debug("获取数据库连接成功: {}", conn);
            
            logger.debug("开启事务...");
            DBUtil.beginTransaction(conn);
            logger.debug("开启事务成功");

            // 设置活动属性
            Date now = new Date();
            logger.debug("设置活动属性前: activity={}", activity);
            activity.setCreatorId(creatorId);
            activity.setUpdaterId(creatorId);
            activity.setCreatorType(creatorType);
            activity.setStatus(Activity.STATUS_PUBLISHED);
            activity.setCurrentParticipants(0);
            activity.setCreateTime(now);
            activity.setUpdateTime(now);
            logger.debug("设置活动属性后: activity={}", activity);

            // 插入活动
            logger.debug("准备插入活动...");
            int rows = activityDAO.insert(conn, activity);
            logger.debug("插入活动结果: rows={}", rows);
            
            if (rows > 0) {
                logger.debug("插入成功，提交事务...");
                DBUtil.commitTransaction(conn);
                logger.debug("提交事务成功，返回活动ID: {}", activity.getId());
                return activity.getId();
            } else {
                logger.debug("插入失败，回滚事务...");
                DBUtil.rollbackTransaction(conn);
                logger.debug("回滚事务成功");
                return null;
            }
        } catch (SQLException e) {
            logger.error("发布活动SQL异常: " + e.getMessage(), e);
            if (conn != null) {
                logger.debug("发生异常，回滚事务...");
                DBUtil.rollbackTransaction(conn);
                logger.debug("回滚事务成功");
            }
            throw e;
        } catch (Exception e) {
            logger.error("发布活动异常: " + e.getMessage(), e);
            if (conn != null) {
                logger.debug("发生异常，回滚事务...");
                DBUtil.rollbackTransaction(conn);
                logger.debug("回滚事务成功");
            }
            throw e;
        } finally {
            if (conn != null) {
                logger.debug("关闭数据库连接...");
                DBUtil.closeConnection(conn);
                logger.debug("关闭数据库连接成功");
            }
            logger.debug("发布活动方法结束");
        }
    }

    @Override
    public Activity getActivityById(Long id) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return activityDAO.selectById(conn, id);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Activity> getActivityList(Integer status, Integer limit, Integer offset) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return activityDAO.selectByStatus(conn, status, limit, offset);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Activity> getActivityListByCreator(Long creatorId, Integer creatorType, Integer limit, Integer offset) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return activityDAO.selectByCreatorId(conn, creatorId, creatorType, limit, offset);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean updateActivityStatus(Long id, Integer status, Long updaterId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            int rows = activityDAO.updateStatus(conn, id, status, updaterId);
            if (rows > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            DBUtil.rollbackTransaction(conn);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean updateActivity(Activity activity, Long updaterId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 设置更新者ID
            activity.setUpdaterId(updaterId);

            int rows = activityDAO.update(conn, activity);
            if (rows > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            DBUtil.rollbackTransaction(conn);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean deleteActivity(Long id) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            int rows = activityDAO.deleteById(conn, id);
            if (rows > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            DBUtil.rollbackTransaction(conn);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public long countActivities(Integer status) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return activityDAO.countByStatus(conn, status);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public long countActivitiesByCreator(Long creatorId, Integer creatorType) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return activityDAO.countByCreatorId(conn, creatorId, creatorType);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean signUpActivity(Long activityId, Long userId) throws SQLException {
        logger.debug("开始报名活动: activityId={}, userId={}", activityId, userId);
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            logger.debug("获取数据库连接成功");
            DBUtil.beginTransaction(conn);
            logger.debug("开启事务成功");

            // 1. 查询活动信息
            Activity activity = activityDAO.selectById(conn, activityId);
            logger.debug("查询活动信息结果: {}", activity);
            if (activity == null) {
                DBUtil.rollbackTransaction(conn);
                logger.debug("活动不存在，回滚事务");
                return false;
            }

            // 2. 检查活动状态是否为已发布
            logger.debug("活动状态: {}, 是否已发布: {}", activity.getStatus(), activity.getStatus() == Activity.STATUS_PUBLISHED);
            if (activity.getStatus() != Activity.STATUS_PUBLISHED) {
                DBUtil.rollbackTransaction(conn);
                logger.debug("活动未发布，回滚事务");
                return false;
            }

            // 3. 检查是否已报名
            ActivitySign existingSign = activitySignDAO.selectByActivityIdAndUserId(conn, activityId, userId);
            logger.debug("检查是否已报名结果: {}", existingSign);
            if (existingSign != null) {
                DBUtil.rollbackTransaction(conn);
                logger.debug("已报名，回滚事务");
                return false;
            }

            // 4. 检查人数是否已满
            logger.debug("当前参与人数: {}, 最大参与人数: {}", activity.getCurrentParticipants(), activity.getMaxParticipants());
            if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
                DBUtil.rollbackTransaction(conn);
                logger.debug("人数已满，回滚事务");
                return false;
            }

            // 5. 创建报名记录
            ActivitySign sign = new ActivitySign();
            sign.setActivityId(activityId);
            sign.setUserId(userId);
            sign.setStatus(ActivitySign.STATUS_APPROVED);
            sign.setCreatorId(userId);
            sign.setUpdaterId(userId); // 默认直接通过
            logger.debug("创建报名记录: {}", sign);

            int signRows = activitySignDAO.insert(conn, sign);
            logger.debug("插入报名记录结果: {}", signRows);
            if (signRows <= 0) {
                DBUtil.rollbackTransaction(conn);
                logger.debug("插入报名记录失败，回滚事务");
                return false;
            }

            // 6. 更新活动当前报名人数
            int newCount = activity.getCurrentParticipants() + 1;
            logger.debug("更新活动参与人数: 从{}到{}", activity.getCurrentParticipants(), newCount);
            int updateRows = activityDAO.updateCurrentParticipants(conn, activityId, newCount);
            logger.debug("更新活动参与人数结果: {}", updateRows);
            if (updateRows <= 0) {
                DBUtil.rollbackTransaction(conn);
                logger.debug("更新活动参与人数失败，回滚事务");
                return false;
            }

            DBUtil.commitTransaction(conn);
            logger.debug("提交事务成功");
            return true;
        } catch (SQLException e) {
            DBUtil.rollbackTransaction(conn);
            logger.error("报名活动SQLException: " + e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            DBUtil.rollbackTransaction(conn);
            logger.error("报名活动Exception: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
            logger.debug("关闭数据库连接成功");
        }
    }

    @Override
    public boolean cancelSignUp(Long activityId, Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 1. 查询报名记录
            ActivitySign sign = activitySignDAO.selectByActivityIdAndUserId(conn, activityId, userId);
            if (sign == null) {
                DBUtil.rollbackTransaction(conn);
                return false;
            }

            // 2. 删除报名记录
            int signRows = activitySignDAO.deleteById(conn, sign.getId());
            if (signRows <= 0) {
                DBUtil.rollbackTransaction(conn);
                return false;
            }

            // 3. 查询活动信息
            Activity activity = activityDAO.selectById(conn, activityId);
            if (activity != null) {
                // 4. 更新活动当前报名人数
                int newCount = Math.max(0, activity.getCurrentParticipants() - 1);
                activityDAO.updateCurrentParticipants(conn, activityId, newCount);
            }

            DBUtil.commitTransaction(conn);
            return true;
        } catch (SQLException e) {
            DBUtil.rollbackTransaction(conn);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean checkUserSignUp(Long activityId, Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            ActivitySign sign = activitySignDAO.selectByActivityIdAndUserId(conn, activityId, userId);
            return sign != null;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<ActivitySign> getActivitySigns(Long activityId, Integer signStatus, Integer limit, Integer offset) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return activitySignDAO.selectByActivityId(conn, activityId, signStatus, limit, offset);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<ActivitySign> getUserActivitySigns(Long userId, Integer signStatus, Integer limit, Integer offset) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return activitySignDAO.selectByUserId(conn, userId, signStatus, limit, offset);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public long countActivitySigns(Long activityId, Integer signStatus) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return activitySignDAO.countByActivityId(conn, activityId, signStatus);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public ActivitySign getActivitySign(Long activityId, Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return activitySignDAO.selectByActivityIdAndUserId(conn, activityId, userId);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean signIn(Long activityId, Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 1. 查询报名记录
            ActivitySign sign = activitySignDAO.selectByActivityIdAndUserId(conn, activityId, userId);
            if (sign == null) {
                DBUtil.rollbackTransaction(conn);
                return false;
            }

            // 2. 检查是否已签到
            if (sign.getCheckinTime() != null) {
                DBUtil.rollbackTransaction(conn);
                return false;
            }

            // 3. 更新签到时间
            Date now = new Date();
            int rows = activitySignDAO.updateCheckinTime(conn, activityId, userId, now);
            if (rows > 0) {
                DBUtil.commitTransaction(conn);
                logger.debug("用户签到成功 - activityId: {}, userId: {}, checkinTime: {}", activityId, userId, now);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            DBUtil.rollbackTransaction(conn);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public Long uploadActivityPhoto(Long activityId, String photoUrl, String description, Long creatorId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 1. 验证活动是否存在
            Activity activity = activityDAO.selectById(conn, activityId);
            if (activity == null) {
                DBUtil.rollbackTransaction(conn);
                return null;
            }

            // 2. 创建照片记录
            ActivityPhoto photo = new ActivityPhoto();
            photo.setActivityId(activityId);
            photo.setPhotoUrl(photoUrl);
            photo.setDescription(description);
            photo.setCreatorId(creatorId);
            photo.setUpdaterId(creatorId);
            photo.setCreateTime(new Date());
            photo.setUpdateTime(new Date());

            int rows = activityPhotoDAO.insert(conn, photo);
            if (rows > 0) {
                DBUtil.commitTransaction(conn);
                return photo.getId();
            } else {
                DBUtil.rollbackTransaction(conn);
                return null;
            }
        } catch (SQLException e) {
            DBUtil.rollbackTransaction(conn);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<ActivityPhoto> getActivityPhotos(Long activityId, Integer limit, Integer offset) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return activityPhotoDAO.selectByActivityId(conn, activityId, limit, offset);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean deleteActivityPhoto(Long photoId, Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 1. 验证照片是否存在
            ActivityPhoto photo = activityPhotoDAO.selectById(conn, photoId);
            if (photo == null) {
                DBUtil.rollbackTransaction(conn);
                return false;
            }

            // 2. 验证用户是否有权限删除（只有照片创建者或物业可以删除）
            Activity activity = activityDAO.selectById(conn, photo.getActivityId());
            boolean isCreator = photo.getCreatorId().equals(userId);
            boolean isProperty = userId.equals(1L) || (activity != null && activity.getCreatorId() != null && activity.getCreatorId().equals(userId) && activity.getCreatorType() != null && activity.getCreatorType().equals(Activity.CREATOR_TYPE_PROPERTY));
            if (!isCreator && !isProperty) {
                DBUtil.rollbackTransaction(conn);
                return false;
            }

            // 3. 删除照片
            int rows = activityPhotoDAO.deleteById(conn, photoId);
            if (rows > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            DBUtil.rollbackTransaction(conn);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public Long addActivityReview(Long activityId, Long userId, Integer rating, String comment) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 1. 验证活动是否存在
            Activity activity = activityDAO.selectById(conn, activityId);
            if (activity == null) {
                DBUtil.rollbackTransaction(conn);
                return null;
            }

            // 2. 验证用户是否可以评价（只有参加过活动的用户可以评价）
            ActivitySign sign = activitySignDAO.selectByActivityIdAndUserId(conn, activityId, userId);
            if (sign == null) {
                DBUtil.rollbackTransaction(conn);
                return null;
            }

            // 3. 验证评分范围
            if (rating < 1 || rating > 5) {
                DBUtil.rollbackTransaction(conn);
                return null;
            }

            // 4. 检查是否已评价
            ActivityReview existingReview = activityReviewDAO.selectByActivityIdAndUserId(conn, activityId, userId);
            if (existingReview != null) {
                // 更新现有评价
                existingReview.setRating(rating);
                existingReview.setComment(comment);
                existingReview.setUpdaterId(userId);
                existingReview.setUpdateTime(new Date());
                int rows = activityReviewDAO.update(conn, existingReview);
                if (rows > 0) {
                    DBUtil.commitTransaction(conn);
                    return existingReview.getId();
                } else {
                    DBUtil.rollbackTransaction(conn);
                    return null;
                }
            }

            // 5. 创建新评价
            ActivityReview review = new ActivityReview();
            review.setActivityId(activityId);
            review.setUserId(userId);
            review.setRating(rating);
            review.setComment(comment);
            review.setCreatorId(userId);
            review.setUpdaterId(userId);
            review.setCreateTime(new Date());
            review.setUpdateTime(new Date());

            int rows = activityReviewDAO.insert(conn, review);
            if (rows > 0) {
                DBUtil.commitTransaction(conn);
                return review.getId();
            } else {
                DBUtil.rollbackTransaction(conn);
                return null;
            }
        } catch (SQLException e) {
            DBUtil.rollbackTransaction(conn);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean updateActivityReview(Long reviewId, Long userId, Integer rating, String comment) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 1. 验证评价是否存在
            ActivityReview review = activityReviewDAO.selectById(conn, reviewId);
            if (review == null) {
                DBUtil.rollbackTransaction(conn);
                return false;
            }

            // 2. 验证用户是否有权限更新（只有评价创建者可以更新）
            if (!review.getUserId().equals(userId)) {
                DBUtil.rollbackTransaction(conn);
                return false;
            }

            // 3. 验证评分范围
            if (rating < 1 || rating > 5) {
                DBUtil.rollbackTransaction(conn);
                return false;
            }

            // 4. 更新评价
            review.setRating(rating);
            review.setComment(comment);
            review.setUpdaterId(userId);
            review.setUpdateTime(new Date());

            int rows = activityReviewDAO.update(conn, review);
            if (rows > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            DBUtil.rollbackTransaction(conn);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<ActivityReview> getActivityReviews(Long activityId, Integer limit, Integer offset) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return activityReviewDAO.selectByActivityId(conn, activityId, limit, offset);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public double getActivityAverageRating(Long activityId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return activityReviewDAO.getAverageRatingByActivityId(conn, activityId);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean canUserReview(Long activityId, Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            // 只有参加过活动的用户可以评价
            ActivitySign sign = activitySignDAO.selectByActivityIdAndUserId(conn, activityId, userId);
            return sign != null;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<ActivitySign> getActivityCheckinRecords(Long activityId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return activitySignDAO.selectCheckedInByActivityId(conn, activityId);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public String getUserNameById(Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            User user = userDAO.selectById(conn, userId);
            if (user != null) {
                return user.getUsername();
            }
            return "未知用户";
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
}