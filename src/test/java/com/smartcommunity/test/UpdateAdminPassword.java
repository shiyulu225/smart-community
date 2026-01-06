package com.smartcommunity.test;

import java.sql.*;

public class UpdateAdminPassword {
    public static void main(String[] args) {
        try {
            String url = "jdbc:mysql://localhost:3306/smart_community?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false";
            String username = "root";
            String password = "syl200402";

            System.out.println("=== 更新admin用户密码 ===");

            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, username, password);

            Statement stmt = conn.createStatement();

            // 更新admin用户的密码为123456的MD5值
            String updateSql = "UPDATE `user` SET `password` = 'e10adc3949ba59abbe56e057f20f883e', `salt` = '123456' WHERE `username` = 'admin'";
            int rowsAffected = stmt.executeUpdate(updateSql);

            if (rowsAffected > 0) {
                System.out.println("✅ admin用户密码更新成功！");
                System.out.println("  新密码: 123456");
                System.out.println("  新密码(加密): e10adc3949ba59abbe56e057f20f883e");
                System.out.println("  新Salt: 123456");
                System.out.println();
                System.out.println("🎉 现在可以使用以下账号登录:");
                System.out.println("  用户名: admin");
                System.out.println("  密码: 123456");
            } else {
                System.out.println("❌ 更新失败，未找到admin用户");
            }

            stmt.close();
            conn.close();
        } catch (Exception e) {
            System.err.println("❌ 更新失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
