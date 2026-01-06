package com.smartcommunity.service.impl;

import com.smartcommunity.dao.CommentDAO;
import com.smartcommunity.dao.MomentDAO;
import com.smartcommunity.dao.impl.CommentDAOImpl;
import com.smartcommunity.dao.impl.MomentDAOImpl;
import com.smartcommunity.model.Comment;
import com.smartcommunity.service.CommentService;
import com.smartcommunity.utils.DBUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 评论服务实现类
 */
public class CommentServiceImpl implements CommentService {
    private static final Logger logger = LogManager.getLogger(CommentServiceImpl.class);
    private CommentDAO commentDAO = new CommentDAOImpl();
    private MomentDAO momentDAO = new MomentDAOImpl();

    @Override
    public boolean addComment(Comment comment) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 设置默认值
            comment.setCreateTime(new Date());
            comment.setUpdateTime(new Date());
            comment.setDeleted(0);
            comment.setVersion(1);

            int commentResult = commentDAO.insert(conn, comment);
            if (commentResult <= 0) {
                DBUtil.rollbackTransaction(conn);
                logger.error("创建评论记录失败");
                return false;
            }

            // 更新动态评论数
            int momentResult = momentDAO.updateCommentCount(conn, comment.getMomentId(), true);
            if (momentResult <= 0) {
                DBUtil.rollbackTransaction(conn);
                logger.error("更新动态评论数失败");
                return false;
            }

            DBUtil.commitTransaction(conn);
            logger.debug("评论成功 - id: {}, momentId: {}", comment.getId(), comment.getMomentId());
            return true;
        } catch (SQLException e) {
            logger.error("评论失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean deleteComment(Long id) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 查询评论信息
            Comment comment = commentDAO.selectById(conn, id);
            if (comment == null) {
                logger.debug("评论不存在 - id: {}", id);
                return true;
            }

            // 删除评论
            int commentResult = commentDAO.deleteById(conn, id);
            if (commentResult <= 0) {
                DBUtil.rollbackTransaction(conn);
                logger.error("删除评论失败");
                return false;
            }

            // 更新动态评论数
            int momentResult = momentDAO.updateCommentCount(conn, comment.getMomentId(), false);
            if (momentResult <= 0) {
                DBUtil.rollbackTransaction(conn);
                logger.error("更新动态评论数失败");
                return false;
            }

            DBUtil.commitTransaction(conn);
            logger.debug("删除评论成功 - id: {}", id);
            return true;
        } catch (SQLException e) {
            logger.error("删除评论失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public Comment getCommentById(Long id) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return commentDAO.selectById(conn, id);
        } catch (SQLException e) {
            logger.error("根据ID查询评论失败: " + e.getMessage(), e);
            return null;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Comment> getCommentsByMomentId(Long momentId, int start, int pageSize) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return commentDAO.selectByMomentId(conn, momentId, start, pageSize);
        } catch (SQLException e) {
            logger.error("根据动态ID查询评论列表失败: " + e.getMessage(), e);
            return null;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Comment> getRepliesByParentId(Long parentId) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return commentDAO.selectByParentId(conn, parentId);
        } catch (SQLException e) {
            logger.error("根据父评论ID查询回复列表失败: " + e.getMessage(), e);
            return null;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public long getCommentCount(Long momentId) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return commentDAO.countByMomentId(conn, momentId);
        } catch (SQLException e) {
            logger.error("获取评论数失败: " + e.getMessage(), e);
            return 0;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
}