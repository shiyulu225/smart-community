package com.smartcommunity.service.impl;

import com.smartcommunity.dao.SecondHandDAO;
import com.smartcommunity.dao.UserDAO;
import com.smartcommunity.dao.impl.SecondHandDAOImpl;
import com.smartcommunity.dao.impl.UserDAOImpl;
import com.smartcommunity.model.SecondHand;
import com.smartcommunity.model.User;
import com.smartcommunity.service.SecondHandService;
import com.smartcommunity.utils.DBUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 二手市场服务实现类
 */
public class SecondHandServiceImpl implements SecondHandService {
    private static final Logger logger = LogManager.getLogger(SecondHandServiceImpl.class);
    private SecondHandDAO secondHandDAO = new SecondHandDAOImpl();
    private UserDAO userDAO = new UserDAOImpl();

    @Override
    public Long publishItem(SecondHand item) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 设置默认值
            item.setStatus(SecondHand.STATUS_AVAILABLE);
            item.setCreateTime(new Date());
            item.setUpdateTime(new Date());

            // 插入二手物品记录
            secondHandDAO.insert(conn, item);
            Long itemId = item.getId();

            DBUtil.commitTransaction(conn);
            return itemId;
        } catch (Exception e) {
            logger.error("发布二手物品失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("发布二手物品失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean updateItem(SecondHand item) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 更新时间
            item.setUpdateTime(new Date());

            // 检查权限：只能更新自己发布的物品
            SecondHand existingItem = secondHandDAO.selectById(conn, item.getId());
            if (existingItem == null || !existingItem.getUserId().equals(item.getUserId())) {
                logger.warn("用户 {} 试图更新不属于自己的二手物品 {}", item.getUserId(), item.getId());
                DBUtil.rollbackTransaction(conn);
                return false;
            }

            // 更新物品信息
            int rowsAffected = secondHandDAO.update(conn, item);

            DBUtil.commitTransaction(conn);
            return rowsAffected > 0;
        } catch (Exception e) {
            logger.error("更新二手物品失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("更新二手物品失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean deleteItem(Long itemId, Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 检查权限：只能删除自己发布的物品
            SecondHand item = secondHandDAO.selectById(conn, itemId);
            if (item == null || !item.getUserId().equals(userId)) {
                logger.warn("用户 {} 试图删除不属于自己的二手物品 {}", userId, itemId);
                DBUtil.rollbackTransaction(conn);
                return false;
            }

            // 删除物品
            int rowsAffected = secondHandDAO.deleteById(conn, itemId);

            DBUtil.commitTransaction(conn);
            return rowsAffected > 0;
        } catch (Exception e) {
            logger.error("删除二手物品失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("删除二手物品失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public SecondHand getItemById(Long itemId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return secondHandDAO.selectById(conn, itemId);
        } catch (Exception e) {
            logger.error("获取二手物品详情失败: " + e.getMessage(), e);
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("获取二手物品详情失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<SecondHand> getItemsByCondition(String category, Double minPrice, Double maxPrice, Integer status, int pageNum, int pageSize) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();

            // 参数验证
            if (pageNum <= 0) {
                pageNum = 1;
            }
            if (pageSize <= 0 || pageSize > 100) {
                pageSize = 10;
            }

            // 计算偏移量
            int offset = (pageNum - 1) * pageSize;

            // 设置默认状态为在售
            if (status == null) {
                status = SecondHand.STATUS_AVAILABLE;
            }

            // 查询物品列表
            return secondHandDAO.selectByCondition(conn, category, minPrice, maxPrice, status, pageSize, offset);
        } catch (Exception e) {
            logger.error("根据条件查询二手物品失败: " + e.getMessage(), e);
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("根据条件查询二手物品失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean updateItemStatus(Long itemId, Long userId, int status) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 检查权限：只能更新自己发布的物品
            SecondHand item = secondHandDAO.selectById(conn, itemId);
            if (item == null || !item.getUserId().equals(userId)) {
                logger.warn("用户 {} 试图更新不属于自己的二手物品 {} 的状态", userId, itemId);
                DBUtil.rollbackTransaction(conn);
                return false;
            }

            // 更新状态
            SecondHand updateItem = new SecondHand();
            updateItem.setId(itemId);
            updateItem.setStatus(status);
            updateItem.setUpdateTime(new Date());

            int rowsAffected = secondHandDAO.update(conn, updateItem);

            DBUtil.commitTransaction(conn);
            return rowsAffected > 0;
        } catch (Exception e) {
            logger.error("更新二手物品状态失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("更新二手物品状态失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
}