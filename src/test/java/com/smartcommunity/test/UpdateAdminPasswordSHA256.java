package com.smartcommunity.test;

import java.security.MessageDigest;
import java.sql.*;

public class UpdateAdminPasswordSHA256 {
    public static void main(String[] args) {
        try {
            String url = "jdbc:mysql://localhost:3306/smart_community?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false";
            String username = "root";
            String password = "syl200402";

            System.out.println("=== 更新admin用户密码(SHA-256) ===");

            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, username, password);

            // 计算密码"123456"的SHA-256加密值
            String plainPassword = "123456";
            String salt = "123456";
            String encryptedPassword = encryptPassword(plainPassword, salt);
            
            System.out.println("原始密码: " + plainPassword);
            System.out.println("Salt: " + salt);
            System.out.println("加密后密码: " + encryptedPassword);
            System.out.println();

            // 更新数据库
            Statement stmt = conn.createStatement();
            String updateSql = "UPDATE `user` SET `password` = '" + encryptedPassword + "', `salt` = '" + salt + "' WHERE `username` = 'admin'";
            int rowsAffected = stmt.executeUpdate(updateSql);

            if (rowsAffected > 0) {
                System.out.println("✅ admin用户密码更新成功！");
                System.out.println();
                System.out.println("🎉 现在可以使用以下账号登录:");
                System.out.println("  用户名: admin");
                System.out.println("  密码: 123456");
                System.out.println();
                System.out.println("加密方式: SHA-256(password + salt)");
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

    private static String encryptPassword(String password, String salt) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        String saltedPassword = password + salt;
        byte[] hash = md.digest(saltedPassword.getBytes("UTF-8"));
        
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
