package com.smartcommunity.service.impl;

import com.smartcommunity.dao.RepairDAO;
import com.smartcommunity.dao.UserDAO;
import com.smartcommunity.dao.impl.RepairDAOImpl;
import com.smartcommunity.dao.impl.UserDAOImpl;
import com.smartcommunity.model.Repair;
import com.smartcommunity.model.User;
import com.smartcommunity.service.RepairService;
import com.smartcommunity.utils.DBUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 报修服务实现类
 */
public class RepairServiceImpl implements RepairService {
    private static final Logger logger = LogManager.getLogger(RepairServiceImpl.class);
    private RepairDAO repairDAO = new RepairDAOImpl();
    private UserDAO userDAO = new UserDAOImpl();

    @Override
    public Long createRepair(Repair repair) throws SQLException {
        // 记录传入的报修对象信息，包括category
        logger.debug("进入createRepair方法，传入的repair对象: userId={}, category={}, title={}", 
                repair.getUserId(), repair.getCategory(), repair.getTitle());
        
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 设置默认值
            repair.setStatus(Repair.STATUS_PENDING);
            repair.setCreateTime(new Date());
            repair.setUpdateTime(new Date());
            
            // 设置默认值后检查category状态
            logger.debug("设置默认值后，repair对象的category: {}", repair.getCategory());

            // 插入报修记录
            logger.debug("准备调用repairDAO.insert，当前repair对象的category: {}", repair.getCategory());
            repairDAO.insert(conn, repair);
            // 获取自动生成的报修ID
            Long repairId = repair.getId();

            DBUtil.commitTransaction(conn);
            return repairId;
        } catch (Exception e) {
            logger.error("创建报修记录失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("创建报修记录失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public Repair getRepairById(Long repairId, Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();

            // 获取报修记录
            Repair repair = repairDAO.selectById(conn, repairId);
            if (repair == null) {
                return null;
            }

            // 检查权限：只能查看自己的报修记录或物业管理员
            User user = userDAO.selectById(conn, userId);
            if (!repair.getUserId().equals(userId) && user.getRole() != User.ROLE_PROPERTY) {
                logger.warn("用户 {} 试图查看不属于自己的报修记录 {}", userId, repairId);
                return null;
            }

            return repair;
        } catch (Exception e) {
            logger.error("获取报修记录失败: " + e.getMessage(), e);
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("获取报修记录失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Repair> getRepairsByUserId(Long userId, Integer status, Integer pageNum, Integer pageSize) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();

            // 参数验证
            if (pageNum == null || pageNum <= 0) {
                pageNum = 1;
            }
            if (pageSize == null || pageSize <= 0) {
                pageSize = 10;
            }

            // 获取报修记录列表
            int offset = (pageNum - 1) * pageSize;
            return repairDAO.selectByUserId(conn, userId, status, pageSize, offset);
        } catch (Exception e) {
            logger.error("获取用户报修记录列表失败: " + e.getMessage(), e);
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("获取用户报修记录列表失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Repair> getRepairsByStatus(Integer status, Integer pageNum, Integer pageSize) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();

            // 参数验证
            if (pageNum == null || pageNum <= 0) {
                pageNum = 1;
            }
            if (pageSize == null || pageSize <= 0) {
                pageSize = 10;
            }

            // 获取报修记录列表
            int offset = (pageNum - 1) * pageSize;
            return repairDAO.selectByStatus(conn, status, pageSize, offset);
        } catch (Exception e) {
            logger.error("根据状态获取报修记录列表失败: " + e.getMessage(), e);
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("根据状态获取报修记录列表失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Repair> getAllRepairs(Integer pageNum, Integer pageSize, Integer status) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();

            // 参数验证
            if (pageNum == null || pageNum <= 0) {
                pageNum = 1;
            }
            if (pageSize == null || pageSize <= 0) {
                pageSize = 10;
            }
            // 如果status为-1，表示查询所有状态
            if (status != null && status == -1) {
                status = null;
            }

            // 获取所有报修记录列表
            int offset = (pageNum - 1) * pageSize;
            return repairDAO.selectAll(conn, pageSize, offset, status);
        } catch (Exception e) {
            logger.error("获取所有报修记录列表失败: " + e.getMessage(), e);
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("获取所有报修记录列表失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public long countRepairsByUserId(Long userId, Integer status) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return repairDAO.countByUserId(conn, userId, status);
        } catch (Exception e) {
            logger.error("统计用户报修记录数量失败: " + e.getMessage(), e);
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("统计用户报修记录数量失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public long countRepairsByStatus(Integer status) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return repairDAO.countByStatus(conn, status);
        } catch (Exception e) {
            logger.error("根据状态统计报修记录数量失败: " + e.getMessage(), e);
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("根据状态统计报修记录数量失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public long countAllRepairs(Integer status) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            // 如果status为-1，表示查询所有状态
            if (status != null && status == -1) {
                status = null;
            }
            return repairDAO.countAll(conn, status);
        } catch (Exception e) {
            logger.error("统计所有报修记录数量失败: " + e.getMessage(), e);
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("统计所有报修记录数量失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean assignRepairman(Long repairId, Long assignedTo, Long operatorId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);
            logger.debug("开始指派维修人员: repairId={}, assignedTo={}, operatorId={}", repairId, assignedTo, operatorId);

            // 检查操作员权限
            User operator = userDAO.selectById(conn, operatorId);
            if (operator == null) {
                logger.warn("操作员 {} 不存在", operatorId);
                return false;
            }
            if (operator.getRole() != User.ROLE_PROPERTY) {
                logger.warn("用户 {} 没有权限指派维修人员，需要物业管理员权限", operatorId);
                return false;
            }

            // 检查报修记录是否存在
            Repair repair = repairDAO.selectById(conn, repairId);
            if (repair == null) {
                logger.warn("报修记录 {} 不存在", repairId);
                return false;
            }

            // 检查维修人员是否存在
            User repairman = userDAO.selectById(conn, assignedTo);
            if (repairman == null) {
                logger.warn("维修人员 {} 不存在", assignedTo);
                return false;
            }
            
            // 检查维修人员是否具有服务提供者角色
            if (repairman.getRole() != User.ROLE_SERVICE_PROVIDER) {
                logger.warn("用户 {} 不是服务提供者角色，无法被指派为维修人员", assignedTo);
                return false;
            }

            // 指派维修人员
            logger.debug("准备更新报修记录 {} 的指派信息，将指派给维修人员 {}", repairId, assignedTo);
            int rows = repairDAO.assignTo(conn, repairId, assignedTo, operatorId);
            
            DBUtil.commitTransaction(conn);
            logger.debug("指派维修人员完成，影响行数: {}", rows);
            return rows > 0;
        } catch (Exception e) {
            logger.error("指派维修人员失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("指派维修人员失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean updateRepairStatus(Long repairId, Integer status, Long operatorId) throws SQLException {
        logger.debug("updateRepairStatus方法被调用: repairId={}, status={}, operatorId={}", repairId, status, operatorId);
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 参数验证
            if (repairId == null || status == null || operatorId == null) {
                logger.warn("参数错误: repairId={}, status={}, operatorId={}", repairId, status, operatorId);
                return false;
            }
            // 验证状态值是否在有效范围内（0-3）
            if (status < 0 || status > 3) {
                logger.warn("无效的状态值: {}", status);
                return false;
            }

            // 检查操作员权限
            User operator = userDAO.selectById(conn, operatorId);
            logger.debug("查询到的操作员信息: operatorId={}, username={}, role={}", 
                        operator != null ? operator.getId() : "null", 
                        operator != null ? operator.getUsername() : "null", 
                        operator != null ? operator.getRole() : "null");
                        
            if (operator == null) {
                logger.warn("用户 {} 不存在", operatorId);
                return false;
            }

            // 检查报修记录
            Repair repair = repairDAO.selectById(conn, repairId);
            logger.debug("查询到的报修记录信息: repairId={}, userId={}, assignedTo={}, currentStatus={}", 
                        repair != null ? repair.getId() : "null", 
                        repair != null ? repair.getUserId() : "null", 
                        repair != null ? repair.getAssignedTo() : "null", 
                        repair != null ? repair.getStatus() : "null");
                        
            if (repair == null) {
                logger.warn("报修记录 {} 不存在", repairId);
                return false;
            }

            // 验证权限：只有用户本人、管理员或被指派的维修人员可以更新状态
            boolean hasPermission = false;
            logger.debug("权限检查: repair.userId={}, operatorId={}, operator.role={}, repair.assignedTo={}", 
                        repair.getUserId(), operatorId, operator.getRole(), repair.getAssignedTo());
                        
            if (repair.getUserId().equals(operatorId)) {
                logger.debug("用户本人权限验证通过");
                hasPermission = true;
            } else if (operator.getRole() == User.ROLE_PROPERTY || operator.getRole() == User.ROLE_SERVICE_PROVIDER) {
                logger.debug("物业管理员或服务提供者权限验证通过");
                hasPermission = true;
            } else if (repair.getAssignedTo() != null && repair.getAssignedTo().equals(operatorId)) {
                logger.debug("被指派维修人员权限验证通过");
                hasPermission = true;
            }

            if (!hasPermission) {
                logger.warn("用户 {} 没有权限更新报修记录 {} 的状态", operatorId, repairId);
                return false;
            }

            // 更新状态
            logger.debug("准备更新报修记录状态: repairId={}, newStatus={}, operatorId={}", repairId, status, operatorId);
            int rows = repairDAO.updateStatus(conn, repairId, status, operatorId);
            logger.debug("状态更新影响的行数: {}", rows);
            
            DBUtil.commitTransaction(conn);
            return rows > 0;
        } catch (Exception e) {
            logger.error("更新报修状态失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("更新报修状态失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean cancelRepair(Long repairId, Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 检查报修记录
            Repair repair = repairDAO.selectById(conn, repairId);
            if (repair == null) {
                logger.warn("报修记录 {} 不存在", repairId);
                return false;
            }

            // 验证权限：只有用户本人可以取消自己的报修
            if (!repair.getUserId().equals(userId)) {
                logger.warn("用户 {} 没有权限取消报修记录 {}", userId, repairId);
                return false;
            }

            // 只有待处理的报修可以取消
            if (repair.getStatus() != Repair.STATUS_PENDING) {
                logger.warn("报修记录 {} 状态为 {}，无法取消", repairId, repair.getStatus());
                return false;
            }

            // 更新状态为已取消
            int rows = repairDAO.updateStatus(conn, repairId, Repair.STATUS_CANCELLED, userId);
            
            DBUtil.commitTransaction(conn);
            return rows > 0;
        } catch (Exception e) {
            logger.error("取消报修失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("取消报修失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean updateRepair(Repair repair, Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 检查报修记录
            Repair existingRepair = repairDAO.selectById(conn, repair.getId());
            if (existingRepair == null) {
                logger.warn("报修记录 {} 不存在", repair.getId());
                return false;
            }

            // 验证权限：只有用户本人可以更新自己的报修
            if (!existingRepair.getUserId().equals(userId)) {
                logger.warn("用户 {} 没有权限更新报修记录 {}", userId, repair.getId());
                return false;
            }

            // 只有待处理的报修可以更新
            if (existingRepair.getStatus() != Repair.STATUS_PENDING) {
                logger.warn("报修记录 {} 状态为 {}，无法更新", repair.getId(), existingRepair.getStatus());
                return false;
            }

            // 设置更新时间
            repair.setUpdateTime(new Date());
            
            // 更新报修记录
            int rows = repairDAO.update(conn, repair);
            
            DBUtil.commitTransaction(conn);
            return rows > 0;
        } catch (Exception e) {
            logger.error("更新报修记录失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("更新报修记录失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public boolean submitRepairEvaluation(Long repairId, Long userId, String evaluationContent, Integer evaluationScore) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);

            // 检查报修记录
            Repair repair = repairDAO.selectById(conn, repairId);
            if (repair == null) {
                logger.warn("报修记录 {} 不存在", repairId);
                return false;
            }

            // 验证权限：只有用户本人可以评价自己的报修
            if (!repair.getUserId().equals(userId)) {
                logger.warn("用户 {} 没有权限评价报修记录 {}", userId, repairId);
                return false;
            }

            // 只有已完成的报修可以评价
            if (repair.getStatus() != Repair.STATUS_COMPLETED) {
                logger.warn("报修记录 {} 状态为 {}，无法评价", repairId, repair.getStatus());
                return false;
            }

            // 验证评价内容长度（10-500字）
            if (evaluationContent == null || evaluationContent.length() < 10 || evaluationContent.length() > 500) {
                logger.warn("评价内容长度必须在10-500字之间");
                return false;
            }

            // 验证评价分数（0-5分）
            if (evaluationScore == null || evaluationScore < 0 || evaluationScore > 5) {
                logger.warn("评价分数必须在0-5分之间");
                return false;
            }

            // 更新评价
            int rows = repairDAO.updateEvaluation(conn, repairId, evaluationContent, evaluationScore);
            
            DBUtil.commitTransaction(conn);
            return rows > 0;
        } catch (Exception e) {
            logger.error("提交评价失败: " + e.getMessage(), e);
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("提交评价失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public List<Repair> getRepairsByAssignedTo(Long assignedTo, Integer status, Integer pageNum, Integer pageSize) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();

            // 参数验证
            if (pageNum == null || pageNum <= 0) {
                pageNum = 1;
            }
            if (pageSize == null || pageSize <= 0) {
                pageSize = 10;
            }
            // 如果status为-1，表示查询所有状态
            if (status != null && status == -1) {
                status = null;
            }

            // 获取报修记录列表
            int offset = (pageNum - 1) * pageSize;
            List<Repair> repairs = repairDAO.selectByAssignedTo(conn, assignedTo, status, pageSize, offset);
            
            // 为每个工单添加用户信息
            for (Repair repair : repairs) {
                // 查询用户信息
                User user = userDAO.selectById(conn, repair.getUserId());
                if (user != null) {
                    // 直接使用setter方法添加用户信息
                    repair.setResidentName(user.getRealName() != null ? user.getRealName() : user.getUsername());
                    repair.setResidentPhone(user.getPhone());
                    repair.setSubmitTime(repair.getCreateTime());
                }
            }
            
            return repairs;
        } catch (Exception e) {
            logger.error("根据指派服务商获取报修记录列表失败: " + e.getMessage(), e);
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("根据指派服务商获取报修记录列表失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public long countRepairsByAssignedTo(Long assignedTo, Integer status) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            // 如果status为-1，表示查询所有状态
            if (status != null && status == -1) {
                status = null;
            }
            return repairDAO.countByAssignedTo(conn, assignedTo, status);
        } catch (Exception e) {
            logger.error("统计指派给指定服务商的报修记录数量失败: " + e.getMessage(), e);
            if (e instanceof SQLException) {
                throw (SQLException) e;
            } else {
                throw new SQLException("统计指派给指定服务商的报修记录数量失败", e);
            }
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
}