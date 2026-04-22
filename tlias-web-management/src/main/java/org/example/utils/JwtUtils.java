package org.example.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

/**
 * JWT令牌操作工具类
 */
public class JwtUtils {
    
    // 密钥，使用足够长的安全密钥
    private static final SecretKey SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256); // 生成安全的密钥
    
    // 过期时间，12小时（毫秒）
    private static final long EXPIRATION_TIME = 12 * 60 * 60 * 1000L;

    /**
     * 生成JWT令牌
     *
     * @param claims JWT中要存储的声明信息
     * @return 生成的JWT令牌字符串
     */
    public static String generateToken(java.util.Map<String, Object> claims) {
        // 生成JWT令牌
        return Jwts.builder()
                .setClaims(claims) // 设置声明
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // 设置过期时间
                .signWith(SECRET_KEY, SignatureAlgorithm.HS256) // 使用HS256算法签名
                .compact(); // 生成并返回JWT字符串
    }

    /**
     * 解析JWT令牌
     *
     * @param token JWT令牌字符串
     * @return 解析后的声明信息
     */
    public static Claims parseToken(String token) {
        try {
            // 解析JWT令牌
            return Jwts.parserBuilder()
                    .setSigningKey(SECRET_KEY) // 设置签名密钥
                    .build()
                    .parseClaimsJws(token) // 解析令牌
                    .getBody(); // 获取声明内容
        } catch (Exception e) {
            throw new RuntimeException("解析JWT令牌失败: " + e.getMessage());
        }
    }
}
