package com.smartcommunity.utils;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

/**
 * AES加密工具类，用于加密存储敏感信息
 */
public class AESUtil {

    // AES算法
    private static final String ALGORITHM = "AES";
    // AES/ECB/PKCS5Padding模式
    private static final String TRANSFORMATION = "AES/ECB/PKCS5Padding";

    /**
     * AES加密
     * @param data 要加密的数据
     * @param key 密钥
     * @return 加密后的数据（Base64编码）
     * @throws Exception 加密异常
     */
    public static String encrypt(String data, String key) throws Exception {
        if (data == null || key == null) {
            return data;
        }
        SecretKeySpec secretKey = new SecretKeySpec(padKey(key), ALGORITHM);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encryptedData = cipher.doFinal(data.getBytes("UTF-8"));
        return Base64.getEncoder().encodeToString(encryptedData);
    }

    /**
     * AES解密
     * @param encryptedData 加密后的数据（Base64编码）
     * @param key 密钥
     * @return 解密后的数据
     * @throws Exception 解密异常
     */
    public static String decrypt(String encryptedData, String key) throws Exception {
        if (encryptedData == null || key == null) {
            return encryptedData;
        }
        SecretKeySpec secretKey = new SecretKeySpec(padKey(key), ALGORITHM);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] decodedData = Base64.getDecoder().decode(encryptedData);
        byte[] decryptedData = cipher.doFinal(decodedData);
        return new String(decryptedData, "UTF-8");
    }

    /**
     * 密钥补位，确保密钥长度为16、24或32字节
     * @param key 原始密钥
     * @return 补位后的密钥
     */
    private static byte[] padKey(String key) {
        byte[] keyBytes = key.getBytes();
        int length = keyBytes.length;
        if (length == 16 || length == 24 || length == 32) {
            return keyBytes;
        }
        
        // 补位到最近的有效长度
        int newLength = 16;
        if (length > 16 && length <= 24) {
            newLength = 24;
        } else if (length > 24) {
            newLength = 32;
        }
        
        byte[] newKey = new byte[newLength];
        System.arraycopy(keyBytes, 0, newKey, 0, Math.min(length, newLength));
        return newKey;
    }

    /**
     * 从配置文件获取AES密钥
     * @return AES密钥
     */
    public static String getAESKey() {
        String key = ConfigManager.getAppProperty("aes.key");
        if (key == null) {
            // 默认密钥，实际部署时应该从配置文件读取
            return "SmartCommunity2024";
        }
        return key;
    }
}