package com.smartcommunity.service.impl;

import com.smartcommunity.dao.MomentDAO;
import com.smartcommunity.dao.impl.MomentDAOImpl;
import com.smartcommunity.model.Moment;
import com.smartcommunity.service.MomentService;
import com.smartcommunity.utils.DBUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 邻里圈动态服务实现类
 */
public class MomentServiceImpl implements MomentService {
    private static final Logger logger = LogManager.getLogger(MomentServiceImpl.class);
    private MomentDAO momentDAO = new MomentDAOImpl();

    @Override
    public boolean createMoment(Moment moment) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 记录请求参数
            logger.debug("创建动态请求参数: userId={}, content={}, images={}", moment.getUserId(), moment.getContent(), moment.getImages());

            // 设置默认值
            moment.setLikeCount(0);
            moment.setCommentCount(0);
            moment.setCreateTime(new Date());
            moment.setUpdateTime(new Date());
            moment.setDeleted(0);
            moment.setVersion(1);

            int result = momentDAO.insert(conn, moment);
            logger.debug("数据库插入结果: {}", result);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                logger.debug("创建动态成功 - id: {}", moment.getId());
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                logger.error("创建动态失败 - 插入结果: {}", result);
                return false;
            }
        } catch (SQLException e) {
            logger.error("创建动态失败: " + e.getMessage(), e);
            logger.error("异常堆栈: {}", e.getStackTrace());
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean deleteMoment(Long id) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            int result = momentDAO.deleteById(conn, id);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                logger.debug("删除动态成功 - id: {}", id);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                logger.error("删除动态失败 - id: {}", id);
                return false;
            }
        } catch (SQLException e) {
            logger.error("删除动态失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            return false;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public Moment getMomentById(Long id) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return momentDAO.selectById(conn, id);
        } catch (SQLException e) {
            logger.error("根据ID查询动态失败: " + e.getMessage(), e);
            return null;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Moment> getMomentList(int start, int pageSize) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return momentDAO.selectByPage(conn, start, pageSize);
        } catch (SQLException e) {
            logger.error("分页查询动态列表失败: " + e.getMessage(), e);
            return null;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Moment> getMomentListByUserId(Long userId, int start, int pageSize) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return momentDAO.selectByUserId(conn, userId, start, pageSize);
        } catch (SQLException e) {
            logger.error("根据用户ID查询动态列表失败: " + e.getMessage(), e);
            return null;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
}