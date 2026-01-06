package com.smartcommunity.utils;

import com.smartcommunity.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类，用于生成和验证JWT令牌
 */
public class JWTUtil {
    private static final Logger logger = LogManager.getLogger(JWTUtil.class);
    
    // JWT配置信息 - 使用配置文件中的固定密钥
    private static final String SECRET_KEY_STRING = ConfigManager.getJwtProperty("jwt.secret", "smartcommunity_super_secret_key_2025_secure_enough_for_hs256_20251218");
    private static final SecretKey SECRET_KEY;
    
    static {
        try {
            // 确保使用UTF-8编码处理密钥，避免不同平台编码问题
            SECRET_KEY = Keys.hmacShaKeyFor(SECRET_KEY_STRING.getBytes("UTF-8"));
            logger.info("JWT密钥初始化成功");
        } catch (Exception e) {
            logger.error("JWT密钥初始化失败: {}", e.getMessage(), e);
            throw new RuntimeException("JWT密钥初始化失败", e);
        }
    }
    private static final long EXPIRATION_TIME = ConfigManager.getJwtExpiration();
    private static final String TOKEN_TYPE = ConfigManager.getJwtProperty("jwt.tokenType", "Bearer");
    private static final String TOKEN_PREFIX = ConfigManager.getJwtProperty("jwt.tokenPrefix", "Bearer ");

    /**
     * 生成JWT令牌
     * @param user 用户对象
     * @return JWT令牌
     */
    public static String generateToken(User user) {
        try {
            logger.debug("开始生成JWT令牌，用户ID: {}", user.getId());
            logger.debug("用户对象字段检查 - username: {}, role: {}, authStatus: {}, householdType: {}, buildingNo: {}, unitNo: {}, roomNo: {}",
                user.getUsername(), user.getRole(), user.getAuthStatus(), 
                (user.getHouseholdType() != null ? user.getHouseholdType() : "null"),
                (user.getBuildingNo() != null ? user.getBuildingNo() : "null"),
                (user.getUnitNo() != null ? user.getUnitNo() : "null"),
                (user.getRoomNo() != null ? user.getRoomNo() : "null"));
            
            // 验证用户对象的关键字段
            if (user.getId() == null) {
                logger.error("用户ID为null，无法生成JWT令牌");
                throw new IllegalArgumentException("用户ID不能为空");
            }
            if (user.getUsername() == null) {
                logger.error("用户名为null，无法生成JWT令牌");
                throw new IllegalArgumentException("用户名不能为空");
            }
            // 用户角色是基本数据类型int，不需要null检查
            if (user.getRole() < 0) {
                logger.error("用户角色无效: {}", user.getRole());
                throw new IllegalArgumentException("用户角色无效");
            }
            
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", user.getId());
            claims.put("username", user.getUsername());
            claims.put("role", user.getRole());
            claims.put("authStatus", user.getAuthStatus());
            
            Date now = new Date();
            Date expirationDate = new Date(now.getTime() + EXPIRATION_TIME);
            
            logger.debug("JWT令牌参数准备完成，claims: {}, subject: {}, issuedAt: {}, expirationDate: {}",
                claims, user.getUsername(), now, expirationDate);
            logger.debug("SECRET_KEY类型: {}, 长度: {}", SECRET_KEY.getClass().getName(), SECRET_KEY.getEncoded().length);
            
            String token = Jwts.builder()
                    .setClaims(claims)
                    .setSubject(user.getUsername())
                    .setIssuedAt(now)
                    .setExpiration(expirationDate)
                    .signWith(SECRET_KEY)
                    .compact();
            
            logger.info("生成JWT令牌成功，用户ID: {}", user.getId());
            logger.debug("生成的JWT令牌: {}", token);
            return token;
        } catch (Exception e) {
            logger.error("生成JWT令牌失败: {}", e.getMessage(), e);
            logger.error("用户信息详情: id={}, username={}, role={}, authStatus={}, householdType={}, buildingNo={}, unitNo={}, roomNo={}", 
                user.getId(), user.getUsername(), user.getRole(), user.getAuthStatus(), user.getHouseholdType(),
                user.getBuildingNo(), user.getUnitNo(), user.getRoomNo());
            logger.error("异常堆栈信息:", e);
            throw new RuntimeException("生成JWT令牌失败: " + e.getMessage(), e);
        }
    }

    /**
     * 从令牌中获取Claims
     * @param token JWT令牌
     * @return Claims对象
     */
    public static Claims getClaimsFromToken(String token) {
        try {
            // 移除令牌类型前缀（同时处理TOKEN_TYPE和TOKEN_PREFIX）
            if (token.startsWith(TOKEN_PREFIX)) {
                token = token.substring(TOKEN_PREFIX.length()).trim();
            } else if (token.startsWith(TOKEN_TYPE)) {
                token = token.substring(TOKEN_TYPE.length()).trim();
            }
            
            return Jwts.parserBuilder()
                    .setSigningKey(SECRET_KEY)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            logger.error("解析JWT令牌失败: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 验证令牌是否有效
     * @param token JWT令牌
     * @return 是否有效
     */
    public static boolean validateToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            if (claims == null) {
                return false;
            }
            
            Date expirationDate = claims.getExpiration();
            Date now = new Date();
            
            // 检查令牌是否过期
            return expirationDate.after(now);
        } catch (Exception e) {
            logger.error("验证JWT令牌失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 从令牌中获取用户ID
     * @param token JWT令牌
     * @return 用户ID
     */
    public static Long getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return claims.get("userId", Long.class);
        }
        return null;
    }

    /**
     * 从令牌中获取用户名
     * @param token JWT令牌
     * @return 用户名
     */
    public static String getUsernameFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return claims.getSubject();
        }
        return null;
    }

    /**
     * 从令牌中获取用户角色
     * @param token JWT令牌
     * @return 用户角色
     */
    public static Integer getRoleFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return claims.get("role", Integer.class);
        }
        return null;
    }

    /**
     * 从令牌中获取实名认证状态
     * @param token JWT令牌
     * @return 实名认证状态
     */
    public static Integer getAuthStatusFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return claims.get("authStatus", Integer.class);
        }
        return null;
    }

    /**
     * 刷新JWT令牌
     * @param token 旧令牌
     * @return 新令牌
     */
    public static String refreshToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            if (claims == null) {
                return null;
            }
            
            Date now = new Date();
            Date expirationDate = new Date(now.getTime() + EXPIRATION_TIME);
            
            // 保持原有claims，更新过期时间
            claims.setIssuedAt(now);
            claims.setExpiration(expirationDate);
            
            String newToken = Jwts.builder()
                    .setClaims(claims)
                    .signWith(SECRET_KEY)
                    .compact();
            
            logger.info("刷新JWT令牌成功，用户ID: {}", claims.get("userId"));
            return newToken;
        } catch (Exception e) {
            logger.error("刷新JWT令牌失败: {}", e.getMessage(), e);
            return null;
        }
    }
}