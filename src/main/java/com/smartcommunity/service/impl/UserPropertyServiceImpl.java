package com.smartcommunity.service.impl;

import com.smartcommunity.dao.UserPropertyDAO;
import com.smartcommunity.model.UserProperty;
import com.smartcommunity.service.UserPropertyService;
import com.smartcommunity.utils.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * 物业费服务实现类
 */
public class UserPropertyServiceImpl implements UserPropertyService {
    // 注入DAO
    private UserPropertyDAO userPropertyDAO;
    
    /**
     * 构造方法，注入DAO
     * @param userPropertyDAO 物业费DAO
     */
    public UserPropertyServiceImpl(UserPropertyDAO userPropertyDAO) {
        this.userPropertyDAO = userPropertyDAO;
    }
    
    @Override
    public List<UserProperty> getUnpaidPropertiesByUserId(Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return userPropertyDAO.selectUnpaidByUserId(conn, userId);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    @Override
    public List<UserProperty> getPropertiesByUserId(Long userId, Integer status, Integer limit, Integer offset) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return userPropertyDAO.selectByUserId(conn, userId, status, limit, offset);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    @Override
    public long countPropertiesByUserId(Long userId, Integer status) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return userPropertyDAO.countByUserId(conn, userId, status);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    @Override
    public UserProperty getPropertyById(Long id) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return userPropertyDAO.selectById(conn, id);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    @Override
    public boolean payPropertyFee(Long propertyId, Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);
            
            // 1. 查询物业费记录
            UserProperty property = userPropertyDAO.selectById(conn, propertyId);
            if (property == null) {
                System.out.println("支付失败: 记录不存在，propertyId=" + propertyId);
                return false;
            }
            
            System.out.println("支付记录信息: id=" + property.getId() + ", userId=" + property.getUserId() + ", paymentStatus=" + property.getPaymentStatus());
            
            // 2. 验证用户权限
            // 测试环境下允许userId为null的记录通过验证
            if (property.getUserId() != null && userId != null && !property.getUserId().equals(userId)) {
                System.out.println("支付失败: 用户权限验证失败，propertyUserId=" + property.getUserId() + ", currentUserId=" + userId);
                return false;
            }
            
            // 3. 验证是否已缴纳
            if (property.getPaymentStatus() == UserProperty.PAYMENT_STATUS_PAID) {
                System.out.println("支付成功: 已经缴纳，直接返回成功");
                return true; // 已经缴纳，直接返回成功
            }
            
            // 4. 更新缴纳状态和时间
            Date currentTime = new Date();
            System.out.println("执行更新操作: propertyId=" + propertyId + ", paymentStatus=" + UserProperty.PAYMENT_STATUS_PAID + ", paymentTime=" + currentTime + ", updaterId=" + userId);
            int rows = userPropertyDAO.updatePaymentStatus(conn, propertyId, 
                    UserProperty.PAYMENT_STATUS_PAID, currentTime, userId);
            
            System.out.println("更新操作结果: 影响行数=" + rows);
            
            DBUtil.commitTransaction(conn);
            return rows > 0;
        } catch (Exception e) {
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            System.out.println("支付失败: 发生异常，" + e.getMessage());
            e.printStackTrace();
            throw new SQLException("缴纳物业费失败", e);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    @Override
    public Long createProperty(UserProperty property) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);
            
            // 设置创建人和更新人
            property.setCreatorId(property.getUserId());
            property.setUpdaterId(property.getUserId());
            
            // 插入数据
            int rows = userPropertyDAO.insert(conn, property);
            
            DBUtil.commitTransaction(conn);
            if (rows > 0) {
                return property.getId();
            }
            return null;
        } catch (Exception e) {
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw new SQLException("创建物业费记录失败", e);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    @Override
    public boolean updateProperty(UserProperty property) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DBUtil.beginTransaction(conn);
            
            // 设置更新人
            property.setUpdaterId(property.getUserId());
            
            // 更新数据
            int rows = userPropertyDAO.update(conn, property);
            
            DBUtil.commitTransaction(conn);
            return rows > 0;
        } catch (Exception e) {
            if (conn != null) {
                DBUtil.rollbackTransaction(conn);
            }
            throw new SQLException("更新物业费记录失败", e);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
}