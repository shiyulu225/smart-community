package com.smartcommunity.test;

import com.smartcommunity.utils.DBUtil;
import com.smartcommunity.utils.JWTUtil;
import com.smartcommunity.service.UserService;
import com.smartcommunity.service.impl.UserServiceImpl;
import com.smartcommunity.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseQueryTest {
    public static void main(String[] args) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            // 使用项目的DBUtil获取连接
            conn = DBUtil.getConnection();
            System.out.println("数据库连接成功");
            
            // 查询testuser3的信息
            String sql = "SELECT id, username, password, salt, role, status FROM user WHERE username = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "testuser3");
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                System.out.println("用户ID: " + rs.getLong("id"));
                System.out.println("用户名: " + rs.getString("username"));
                System.out.println("密码哈希: " + rs.getString("password"));
                System.out.println("Salt: " + rs.getString("salt"));
                System.out.println("角色: " + rs.getInt("role"));
                System.out.println("状态: " + rs.getInt("status"));
            } else {
                System.out.println("未找到用户testuser3");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // 使用项目的DBUtil关闭连接
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) DBUtil.closeConnection(conn);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}