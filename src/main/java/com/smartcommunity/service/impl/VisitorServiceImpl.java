package com.smartcommunity.service.impl;

import com.smartcommunity.dao.VisitorDAO;
import com.smartcommunity.dao.impl.VisitorDAOImpl;
import com.smartcommunity.model.User;
import com.smartcommunity.model.Visitor;
import com.smartcommunity.service.UserService;
import com.smartcommunity.service.VisitorService;
import com.smartcommunity.utils.DBUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 访客服务实现类
 */
public class VisitorServiceImpl implements VisitorService {
    private static final Logger logger = LogManager.getLogger(VisitorServiceImpl.class);
    private VisitorDAO visitorDAO = new VisitorDAOImpl();
    private UserService userService = new UserServiceImpl();

    @Override
    public boolean addVisitor(Visitor visitor) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 设置默认值，但保留已经设置的字段
            Date now = new Date();
            if (visitor.getCreateTime() == null) {
                visitor.setCreateTime(now);
            }
            if (visitor.getUpdateTime() == null) {
                visitor.setUpdateTime(now);
            }
            if (visitor.getVisitTime() == null) {
                visitor.setVisitTime(now);
            }
            if (visitor.getDeleted() == null) {
                visitor.setDeleted(0);
            }
            if (visitor.getVersion() == null) {
                visitor.setVersion(1);
            }
            
            // 验证居民ID是否存在
            if (visitor.getResidentId() != null) {
                logger.debug("验证居民ID: {} 是否存在", visitor.getResidentId());
                User resident = userService.getUserById(visitor.getResidentId());
                if (resident == null) {
                    logger.error("居民ID: {} 不存在", visitor.getResidentId());
                    throw new SQLException("居民ID不存在: " + visitor.getResidentId());
                } else {
                    logger.debug("找到居民: {}, ID: {}, 角色: {}", resident.getRealName(), resident.getId(), resident.getRole());
                }
            }

            // 记录访客对象的所有属性值
            logger.debug("准备插入访客记录: 姓名={}, 手机号={}, 来访时间={}, 居民ID={}, 备注={}, 创建时间={}, 更新时间={}, 创建者ID={}, 更新者ID={}, 删除标记={}, 版本号={}",
                visitor.getName(), visitor.getPhone(), visitor.getVisitTime(), visitor.getResidentId(),
                visitor.getRemark(), visitor.getCreateTime(), visitor.getUpdateTime(), visitor.getCreatorId(),
                visitor.getUpdaterId(), visitor.getDeleted(), visitor.getVersion());

            // 插入访客数据
            int result = visitorDAO.insert(conn, visitor);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                logger.info("访客记录插入成功: ID={}", visitor.getId());
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                logger.error("访客记录插入失败: 未影响任何行");
                return false;
            }
        } catch (SQLException e) {
            logger.error("添加访客记录失败: " + e.getMessage(), e);
            logger.error("访客数据详情: 姓名={}, 手机号={}, 居民ID={}", visitor.getName(), visitor.getPhone(), visitor.getResidentId());
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean deleteVisitorById(Long id) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 软删除访客记录
            int result = visitorDAO.deleteById(conn, id);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            logger.error("删除访客记录失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean updateVisitor(Visitor visitor) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 检查访客记录是否存在
            Visitor existingVisitor = visitorDAO.selectById(conn, visitor.getId());
            if (existingVisitor == null) {
                throw new SQLException("访客记录不存在");
            }

            // 更新时间
            visitor.setUpdateTime(new Date());

            // 更新访客数据
            int result = visitorDAO.update(conn, visitor);
            if (result > 0) {
                DBUtil.commitTransaction(conn);
                return true;
            } else {
                DBUtil.rollbackTransaction(conn);
                return false;
            }
        } catch (SQLException e) {
            logger.error("更新访客记录失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public Visitor getVisitorById(Long id) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return visitorDAO.selectById(conn, id);
        } catch (SQLException e) {
            logger.error("根据ID查询访客记录失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Visitor> getAllVisitors() throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return visitorDAO.selectAll(conn);
        } catch (SQLException e) {
            logger.error("查询所有访客记录失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Visitor> getVisitorsByResidentId(Long residentId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return visitorDAO.selectByResidentId(conn, residentId);
        } catch (SQLException e) {
            logger.error("根据居民ID查询访客记录失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Visitor> getVisitorsByPhone(String phone) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return visitorDAO.selectByPhone(conn, phone);
        } catch (SQLException e) {
            logger.error("根据手机号查询访客记录失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Visitor> getVisitorsByVisitTimeRange(Date startTime, Date endTime) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return visitorDAO.selectByVisitTimeRange(conn, startTime, endTime);
        } catch (SQLException e) {
            logger.error("根据来访时间范围查询访客记录失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Visitor> getVisitorsByPage(int pageNum, int pageSize) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            // 计算起始索引
            int startIndex = (pageNum - 1) * pageSize;
            return visitorDAO.selectByPage(conn, startIndex, pageSize);
        } catch (SQLException e) {
            logger.error("分页查询访客记录失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public int getVisitorsCount() throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return visitorDAO.selectCount(conn);
        } catch (SQLException e) {
            logger.error("获取访客记录总数失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Visitor> getVisitorsByResidentIdAndTimeRange(Long residentId, Date startTime, Date endTime) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return visitorDAO.selectByResidentIdAndTimeRange(conn, residentId, startTime, endTime);
        } catch (SQLException e) {
            logger.error("根据居民ID和时间范围查询访客记录失败: " + e.getMessage(), e);
            throw e;
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
}
