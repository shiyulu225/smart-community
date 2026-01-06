package com.smartcommunity.dao.impl;

import com.smartcommunity.utils.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Date;

/**
 * 修复数据库中的乱码数据
 */
public class FixGarbledData {
    public static void main(String[] args) {
        Connection conn = null;
        PreparedStatement ps = null;
        
        try {
            // 获取数据库连接
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 修复id=1的活动记录
            String updateSQL = "UPDATE activity SET title = ?, description = ?, update_time = ? WHERE id = ?";
            ps = conn.prepareStatement(updateSQL);
            ps.setString(1, "社区健身活动");
            ps.setString(2, "每周三下午在社区公园开展的健身活动");
            ps.setTimestamp(3, new java.sql.Timestamp(new Date().getTime()));
            ps.setLong(4, 1L);
            
            int rows = ps.executeUpdate();
            System.out.println("修复了 " + rows + " 条记录");
            
            // 提交事务
            conn.commit();
            System.out.println("数据修复完成");
            
        } catch (SQLException e) {
            System.err.println("数据修复失败: " + e.getMessage());
            e.printStackTrace();
            // 回滚事务
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("事务回滚失败: " + ex.getMessage());
                }
            }
        } finally {
            // 关闭资源
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    System.err.println("关闭PreparedStatement失败: " + e.getMessage());
                }
            }
            DBUtil.closeConnection(conn);
        }
    }
}
