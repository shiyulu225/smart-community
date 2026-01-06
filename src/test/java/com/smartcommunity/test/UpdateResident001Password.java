package com.smartcommunity.test;

import java.security.MessageDigest;
import java.sql.*;

public class UpdateResident001Password {
    public static void main(String[] args) {
        try {
            String url = "jdbc:mysql://localhost:3306/smart_community?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false";
            String username = "root";
            String password = "syl200402";

            System.out.println("=== 更新resident001用户密码 ===");

            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, username, password);

            // 计算密码"abc123"的SHA-256加密值
            String plainPassword = "abc123";
            String salt = "abc123";
            String encryptedPassword = encryptPassword(plainPassword, salt);
            
            System.out.println("原始密码: " + plainPassword);
            System.out.println("Salt: " + salt);
            System.out.println("加密后密码: " + encryptedPassword);
            System.out.println();

            // 更新resident001用户的密码
            Statement stmt = conn.createStatement();
            String updateSql = "UPDATE `user` SET `password` = '" + encryptedPassword + "', `salt` = '" + salt + "' WHERE `username` = 'resident001'";
            int rowsAffected = stmt.executeUpdate(updateSql);

            if (rowsAffected > 0) {
                System.out.println("✅ resident001用户密码更新成功！");
                System.out.println();
                System.out.println("🎉 现在可以使用以下账号登录:");
                System.out.println("  用户名: resident001");
                System.out.println("  密码: abc123");
                System.out.println("  角色: 居民");
            } else {
                System.out.println("❌ 更新失败，未找到resident001用户");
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
