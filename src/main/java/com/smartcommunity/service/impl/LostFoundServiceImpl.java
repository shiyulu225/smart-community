package com.smartcommunity.service.impl;

import com.smartcommunity.dao.LostFoundDAO;
import com.smartcommunity.dao.impl.LostFoundDAOImpl;
import com.smartcommunity.model.LostFound;
import com.smartcommunity.service.LostFoundService;
import com.smartcommunity.utils.DBUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 失物招领服务实现类
 */
public class LostFoundServiceImpl implements LostFoundService {
    private static final Logger logger = LogManager.getLogger(LostFoundServiceImpl.class);
    private final LostFoundDAO lostFoundDAO;

    public LostFoundServiceImpl() {
        this.lostFoundDAO = new LostFoundDAOImpl();
    }

    /**
     * 发布失物招领
     * @param lostFound 失物招领对象
     * @return 失物招领ID
     * @throws SQLException SQLException
     */
    @Override
    public Long publishLostFound(LostFound lostFound) throws SQLException {
        if (lostFound == null) {
            throw new IllegalArgumentException("失物招领信息不能为空");
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 设置默认状态和时间
            if (lostFound.getStatus() == 0) {
                lostFound.setStatus(LostFound.STATUS_LOST);
            }
            Date now = new Date();
            lostFound.setCreateTime(now);
            lostFound.setUpdateTime(now);
            
            lostFoundDAO.insert(conn, lostFound);
            conn.commit();
            
            logger.info("成功发布失物招领，ID: {}", lostFound.getId());
            return lostFound.getId();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("回滚发布失物招领操作失败", ex);
                }
            }
            logger.error("发布失物招领失败", e);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    logger.error("恢复自动提交失败", e);
                }
                lostFoundDAO.closeResource(conn, null, null);
            }
        }
    }

    /**
     * 更新失物招领信息
     * @param lostFound 失物招领对象
     * @return 是否更新成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean updateLostFound(LostFound lostFound) throws SQLException {
        if (lostFound == null || lostFound.getId() == null) {
            throw new IllegalArgumentException("失物招领信息或ID不能为空");
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 更新时间
            lostFound.setUpdateTime(new Date());
            
            int rows = lostFoundDAO.update(conn, lostFound);
            conn.commit();
            
            logger.info("更新失物招领成功，ID: {}", lostFound.getId());
            return rows > 0;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("回滚更新失物招领操作失败", ex);
                }
            }
            logger.error("更新失物招领失败", e);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    logger.error("恢复自动提交失败", e);
                }
                lostFoundDAO.closeResource(conn, null, null);
            }
        }
    }

    /**
     * 删除失物招领
     * @param id 失物招领ID
     * @param userId 用户ID
     * @return 是否删除成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean deleteLostFound(Long id, Long userId) throws SQLException {
        if (id == null || userId == null) {
            throw new IllegalArgumentException("失物招领ID和用户ID不能为空");
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 验证是否为发布者
            LostFound lostFound = lostFoundDAO.selectById(conn, id);
            if (lostFound == null) {
                logger.warn("失物招领不存在，ID: {}", id);
                return false;
            }
            if (!lostFound.getUserId().equals(userId)) {
                logger.warn("用户没有权限删除此失物招领，用户ID: {}, 失物招领ID: {}", userId, id);
                return false;
            }
            
            int rows = lostFoundDAO.deleteById(conn, id);
            conn.commit();
            
            logger.info("删除失物招领成功，ID: {}", id);
            return rows > 0;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("回滚删除失物招领操作失败", ex);
                }
            }
            logger.error("删除失物招领失败", e);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    logger.error("恢复自动提交失败", e);
                }
                lostFoundDAO.closeResource(conn, null, null);
            }
        }
    }

    /**
     * 根据ID获取失物招领详情
     * @param id 失物招领ID
     * @return 失物招领对象
     * @throws SQLException SQLException
     */
    @Override
    public LostFound getLostFoundById(Long id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("失物招领ID不能为空");
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return lostFoundDAO.selectById(conn, id);
        } finally {
            lostFoundDAO.closeResource(conn, null, null);
        }
    }

    /**
     * 根据用户ID获取失物招领列表
     * @param userId 用户ID
     * @return 失物招领列表
     * @throws SQLException SQLException
     */
    @Override
    public List<LostFound> getLostFoundsByUserId(Long userId) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }

        return lostFoundDAO.getByUserId(userId);
    }

    /**
     * 根据状态获取失物招领列表
     * @param status 状态
     * @return 失物招领列表
     * @throws SQLException SQLException
     */
    @Override
    public List<LostFound> getLostFoundsByStatus(int status) throws SQLException {
        return lostFoundDAO.getByStatus(status);
    }

    /**
     * 搜索失物招领
     * @param keyword 搜索关键词
     * @return 失物招领列表
     * @throws SQLException SQLException
     */
    @Override
    public List<LostFound> searchLostFounds(String keyword) throws SQLException {
        if (keyword == null || keyword.isEmpty()) {
            return lostFoundDAO.getByStatus(LostFound.STATUS_LOST);
        }

        return lostFoundDAO.search(keyword);
    }

    /**
     * 更新失物招领状态
     * @param id 失物招领ID
     * @param userId 用户ID
     * @param status 新状态
     * @return 是否更新成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean updateStatus(Long id, Long userId, int status) throws SQLException {
        if (id == null || userId == null) {
            throw new IllegalArgumentException("失物招领ID和用户ID不能为空");
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 验证是否为发布者
            LostFound lostFound = lostFoundDAO.selectById(conn, id);
            if (lostFound == null) {
                logger.warn("失物招领不存在，ID: {}", id);
                return false;
            }
            if (!lostFound.getUserId().equals(userId)) {
                logger.warn("用户没有权限更新此失物招领状态，用户ID: {}, 失物招领ID: {}", userId, id);
                return false;
            }
            
            boolean result = lostFoundDAO.updateStatus(id, status);
            conn.commit();
            
            logger.info("更新失物招领状态成功，ID: {}, 新状态: {}", id, status);
            return result;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("回滚更新失物招领状态操作失败", ex);
                }
            }
            logger.error("更新失物招领状态失败", e);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    logger.error("恢复自动提交失败", e);
                }
                lostFoundDAO.closeResource(conn, null, null);
            }
        }
    }

    /**
     * 认领失物
     * @param id 失物招领ID
     * @param userId 认领人ID
     * @return 是否认领成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean claimLostItem(Long id, Long userId) throws SQLException {
        if (id == null || userId == null) {
            throw new IllegalArgumentException("失物招领ID和认领人ID不能为空");
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 验证失物招领是否存在且处于丢失状态
            LostFound lostFound = lostFoundDAO.selectById(conn, id);
            if (lostFound == null) {
                logger.warn("失物招领不存在，ID: {}", id);
                return false;
            }
            if (lostFound.getStatus() != LostFound.STATUS_LOST) {
                logger.warn("此失物已被认领或状态已变更，ID: {}", id);
                return false;
            }
            
            // 更新认领信息
            boolean result = lostFoundDAO.updateClaim(id, userId);
            conn.commit();
            
            logger.info("认领失物成功，ID: {}, 认领人: {}", id, userId);
            return result;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("回滚认领失物操作失败", ex);
                }
            }
            logger.error("认领失物失败", e);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    logger.error("恢复自动提交失败", e);
                }
                lostFoundDAO.closeResource(conn, null, null);
            }
        }
    }

    /**
     * 获取所有失物招领列表
     * @return 失物招领列表
     * @throws SQLException SQLException
     */
    @Override
    public List<LostFound> getAllLostFounds() throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return lostFoundDAO.selectAll(conn);
        } catch (SQLException e) {
            logger.error("获取所有失物招领列表失败", e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
}