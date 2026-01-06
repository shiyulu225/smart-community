package com.smartcommunity.service.impl;

import com.smartcommunity.dao.LikeDAO;
import com.smartcommunity.dao.MomentDAO;
import com.smartcommunity.dao.impl.LikeDAOImpl;
import com.smartcommunity.dao.impl.MomentDAOImpl;
import com.smartcommunity.model.Like;
import com.smartcommunity.service.LikeService;
import com.smartcommunity.utils.DBUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;

/**
 * 点赞服务实现类
 */
public class LikeServiceImpl implements LikeService {
    private static final Logger logger = LogManager.getLogger(LikeServiceImpl.class);
    private LikeDAO likeDAO = new LikeDAOImpl();
    private MomentDAO momentDAO = new MomentDAOImpl();

    @Override
    public boolean likeMoment(Long userId, Long momentId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 检查是否已经点赞
            Like existingLike = likeDAO.selectByUserIdAndMomentId(conn, userId, momentId);
            if (existingLike != null) {
                logger.debug("用户已经点赞该动态 - userId: {}, momentId: {}", userId, momentId);
                return true;
            }

            // 创建点赞记录
            Like like = new Like();
            like.setUserId(userId);
            like.setMomentId(momentId);
            like.setCreateTime(new Date());
            like.setUpdateTime(new Date());
            like.setDeleted(0);
            like.setVersion(1);

            int likeResult = likeDAO.insert(conn, like);
            if (likeResult <= 0) {
                DBUtil.rollbackTransaction(conn);
                logger.error("创建点赞记录失败");
                return false;
            }

            // 更新动态点赞数
            int momentResult = momentDAO.updateLikeCount(conn, momentId, true);
            if (momentResult <= 0) {
                DBUtil.rollbackTransaction(conn);
                logger.error("更新动态点赞数失败");
                return false;
            }

            DBUtil.commitTransaction(conn);
            logger.debug("点赞成功 - userId: {}, momentId: {}", userId, momentId);
            return true;
        } catch (SQLException e) {
            logger.error("点赞失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean unlikeMoment(Long userId, Long momentId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 检查是否已经点赞
            Like existingLike = likeDAO.selectByUserIdAndMomentId(conn, userId, momentId);
            if (existingLike == null) {
                logger.debug("用户未点赞该动态 - userId: {}, momentId: {}", userId, momentId);
                return true;
            }

            // 删除点赞记录
            int likeResult = likeDAO.deleteByUserIdAndMomentId(conn, userId, momentId);
            if (likeResult <= 0) {
                DBUtil.rollbackTransaction(conn);
                logger.error("删除点赞记录失败");
                return false;
            }

            // 更新动态点赞数
            int momentResult = momentDAO.updateLikeCount(conn, momentId, false);
            if (momentResult <= 0) {
                DBUtil.rollbackTransaction(conn);
                logger.error("更新动态点赞数失败");
                return false;
            }

            DBUtil.commitTransaction(conn);
            logger.debug("取消点赞成功 - userId: {}, momentId: {}", userId, momentId);
            return true;
        } catch (SQLException e) {
            logger.error("取消点赞失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean isLiked(Long userId, Long momentId) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            Like like = likeDAO.selectByUserIdAndMomentId(conn, userId, momentId);
            return like != null;
        } catch (SQLException e) {
            logger.error("检查点赞状态失败: " + e.getMessage(), e);
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public long getLikeCount(Long momentId) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return likeDAO.countByMomentId(conn, momentId);
        } catch (SQLException e) {
            logger.error("获取点赞数失败: " + e.getMessage(), e);
            return 0;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
}