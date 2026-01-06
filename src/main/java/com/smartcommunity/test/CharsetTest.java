package com.smartcommunity.test;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

/**
 * 测试字符集对密码加密的影响
 */
public class CharsetTest {
    public static void main(String[] args) throws NoSuchAlgorithmException {
        String password = "password123";
        String salt = "lvarrufolQet0zOg"; // 从数据库查询得到的salt
        
        // 测试不同字符集
        testWithCharset(password, salt, StandardCharsets.UTF_8.name());
        testWithCharset(password, salt, StandardCharsets.ISO_8859_1.name());
        testWithCharset(password, salt, StandardCharsets.UTF_16.name());
        
        // 使用平台默认字符集
        String saltedPassword = password + salt;
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(saltedPassword.getBytes());
        System.out.println("平台默认字符集加密后密码: " + bytesToHex(hash));
        
        // 数据库中存储的密码哈希
        System.out.println("数据库中存储的哈希: 508c8c2be44021d80b67ef1745dce9f5f8cb9e8da457144a3674f6f901647ddb");
    }
    
    private static void testWithCharset(String password, String salt, String charsetName) throws NoSuchAlgorithmException {
        try {
            String saltedPassword = password + salt;
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(saltedPassword.getBytes(charsetName));
            System.out.println(charsetName + " 加密后密码: " + bytesToHex(hash));
        } catch (Exception e) {
            System.out.println(charsetName + " 字符集测试失败: " + e.getMessage());
        }
    }
    
    private static String bytesToHex(byte[] hash) {
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}