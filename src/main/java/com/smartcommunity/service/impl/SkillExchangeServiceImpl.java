package com.smartcommunity.service.impl;

import com.smartcommunity.dao.SkillExchangeDAO;
import com.smartcommunity.dao.impl.SkillExchangeDAOImpl;
import com.smartcommunity.model.SkillExchange;
import com.smartcommunity.service.SkillExchangeService;
import com.smartcommunity.utils.DBUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 技能交换服务实现类
 */
public class SkillExchangeServiceImpl implements SkillExchangeService {
    private static final Logger logger = LogManager.getLogger(SkillExchangeServiceImpl.class);
    private final SkillExchangeDAO skillExchangeDAO;

    public SkillExchangeServiceImpl() {
        this.skillExchangeDAO = new SkillExchangeDAOImpl();
    }

    /**
     * 发布技能交换
     * @param skillExchange 技能交换对象
     * @return 技能交换ID
     * @throws SQLException SQLException
     */
    @Override
    public Long publishSkillExchange(SkillExchange skillExchange) throws SQLException {
        if (skillExchange == null) {
            throw new IllegalArgumentException("技能交换信息不能为空");
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 设置默认状态和时间
            if (skillExchange.getStatus() == 0) {
                skillExchange.setStatus(SkillExchange.STATUS_AVAILABLE);
            }
            Date now = new Date();
            skillExchange.setCreateTime(now);
            skillExchange.setUpdateTime(now);
            
            skillExchangeDAO.insert(conn, skillExchange);
            conn.commit();
            
            logger.info("成功发布技能交换，ID: {}", skillExchange.getId());
            return skillExchange.getId();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("回滚发布技能交换操作失败", ex);
                }
            }
            logger.error("发布技能交换失败", e);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    logger.error("恢复自动提交失败", e);
                }
                DBUtil.closeConnection(conn);
            }
        }
    }

    /**
     * 更新技能交换信息
     * @param skillExchange 技能交换对象
     * @return 是否更新成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean updateSkillExchange(SkillExchange skillExchange) throws SQLException {
        if (skillExchange == null || skillExchange.getId() == null) {
            throw new IllegalArgumentException("技能交换信息或ID不能为空");
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 更新时间
            skillExchange.setUpdateTime(new Date());
            
            int rows = skillExchangeDAO.update(conn, skillExchange);
            conn.commit();
            
            logger.info("更新技能交换成功，ID: {}", skillExchange.getId());
            return rows > 0;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("回滚更新技能交换操作失败", ex);
                }
            }
            logger.error("更新技能交换失败", e);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    logger.error("恢复自动提交失败", e);
                }
                DBUtil.closeConnection(conn);
            }
        }
    }

    /**
     * 删除技能交换
     * @param id 技能交换ID
     * @param userId 用户ID
     * @return 是否删除成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean deleteSkillExchange(Long id, Long userId) throws SQLException {
        if (id == null || userId == null) {
            throw new IllegalArgumentException("技能交换ID和用户ID不能为空");
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 验证是否为发布者
            SkillExchange skillExchange = skillExchangeDAO.selectById(conn, id);
            if (skillExchange == null) {
                logger.warn("技能交换不存在，ID: {}", id);
                return false;
            }
            if (!skillExchange.getUserId().equals(userId)) {
                logger.warn("用户没有权限删除此技能交换，用户ID: {}, 技能交换ID: {}", userId, id);
                return false;
            }
            
            int rows = skillExchangeDAO.deleteById(conn, id);
            conn.commit();
            
            logger.info("删除技能交换成功，ID: {}", id);
            return rows > 0;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("回滚删除技能交换操作失败", ex);
                }
            }
            logger.error("删除技能交换失败", e);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    logger.error("恢复自动提交失败", e);
                }
                DBUtil.closeConnection(conn);
            }
        }
    }

    /**
     * 根据ID获取技能交换详情
     * @param id 技能交换ID
     * @return 技能交换对象
     * @throws SQLException SQLException
     */
    @Override
    public SkillExchange getSkillExchangeById(Long id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("技能交换ID不能为空");
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return skillExchangeDAO.selectById(conn, id);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    /**
     * 根据用户ID获取技能交换列表
     * @param userId 用户ID
     * @return 技能交换列表
     * @throws SQLException SQLException
     */
    @Override
    public List<SkillExchange> getSkillExchangesByUserId(Long userId) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }

        return skillExchangeDAO.getByUserId(userId);
    }

    /**
     * 根据技能类型获取技能交换列表
     * @param skillType 技能类型
     * @return 技能交换列表
     * @throws SQLException SQLException
     */
    @Override
    public List<SkillExchange> getSkillExchangesByType(String skillType) throws SQLException {
        if (skillType == null || skillType.isEmpty()) {
            throw new IllegalArgumentException("技能类型不能为空");
        }

        return skillExchangeDAO.getBySkillType(skillType);
    }

    /**
     * 搜索技能交换
     * @param keyword 搜索关键词
     * @return 技能交换列表
     * @throws SQLException SQLException
     */
    @Override
    public List<SkillExchange> searchSkillExchanges(String keyword) throws SQLException {
        if (keyword == null || keyword.isEmpty()) {
            return skillExchangeDAO.getByStatus(SkillExchange.STATUS_AVAILABLE);
        }

        return skillExchangeDAO.search(keyword);
    }

    /**
     * 更新技能交换状态
     * @param id 技能交换ID
     * @param userId 用户ID
     * @param status 新状态
     * @return 是否更新成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean updateStatus(Long id, Long userId, int status) throws SQLException {
        if (id == null || userId == null) {
            throw new IllegalArgumentException("技能交换ID和用户ID不能为空");
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 验证是否为发布者
            SkillExchange skillExchange = skillExchangeDAO.selectById(conn, id);
            if (skillExchange == null) {
                logger.warn("技能交换不存在，ID: {}", id);
                return false;
            }
            if (!skillExchange.getUserId().equals(userId)) {
                logger.warn("用户没有权限更新此技能交换状态，用户ID: {}, 技能交换ID: {}", userId, id);
                return false;
            }
            
            boolean result = skillExchangeDAO.updateStatus(id, status);
            conn.commit();
            
            logger.info("更新技能交换状态成功，ID: {}, 新状态: {}", id, status);
            return result;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("回滚更新技能交换状态操作失败", ex);
                }
            }
            logger.error("更新技能交换状态失败", e);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    logger.error("恢复自动提交失败", e);
                }
                DBUtil.closeConnection(conn);
            }
        }
    }

    /**
     * 完成技能交换
     * @param id 技能交换ID
     * @param userId 用户ID
     * @param exchangedWith 交换对象ID
     * @param completionTime 完成时间
     * @return 是否完成成功
     * @throws SQLException SQLException
     */
    @Override
    public boolean completeExchange(Long id, Long userId, Long exchangedWith, Date completionTime) throws SQLException {
        if (id == null || userId == null || exchangedWith == null) {
            throw new IllegalArgumentException("技能交换ID、用户ID和交换对象ID不能为空");
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 验证是否为发布者
            SkillExchange skillExchange = skillExchangeDAO.selectById(conn, id);
            if (skillExchange == null) {
                logger.warn("技能交换不存在，ID: {}", id);
                return false;
            }
            if (!skillExchange.getUserId().equals(userId)) {
                logger.warn("用户没有权限完成此技能交换，用户ID: {}, 技能交换ID: {}", userId, id);
                return false;
            }
            
            // 更新完成信息
            boolean result = skillExchangeDAO.updateCompletion(id, exchangedWith, completionTime);
            conn.commit();
            
            logger.info("完成技能交换成功，ID: {}, 交换对象: {}", id, exchangedWith);
            return result;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("回滚完成技能交换操作失败", ex);
                }
            }
            logger.error("完成技能交换失败", e);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    logger.error("恢复自动提交失败", e);
                }
                DBUtil.closeConnection(conn);
            }
        }
    }
}