package com.blog.blogsystem.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {
    // 1. 64位以上的密钥（已满足HS512要求）
    private static final String SECRET_KEY = "abcdefghijklmnopqrstuvwxyz1234567890abcdefghijklmnopqrstuvwxyz1234567890abcdefghijklmnopqrstuvwxyz1234567890";
    private static final long EXPIRATION_TIME = 86400000; // 1天
    // 2. 预生成SecretKey对象（避免每次签名/解析都重新生成，且自动适配HS512）
    private static final SecretKey SIGNING_KEY = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    /**
     * 生成JWT令牌
     */
    public String generateToken(Integer userId, String username) {
        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                // 关键修改：使用预生成的SecretKey，而非直接传字符串
                .signWith(SIGNING_KEY)
                .compact();
    }

    /**
     * 从令牌解析用户ID（增加异常处理）
     */
    public Integer getUserIdFromToken(String token) {
        // 空值校验
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        try {
            Claims claims = Jwts.parserBuilder()
                    // 关键修改：使用相同的SecretKey解析
                    .setSigningKey(SIGNING_KEY)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims.get("userId", Integer.class);
        } catch (Exception e) {
            // 捕获所有JWT解析异常（过期、签名错误、格式错误等）
            e.printStackTrace(); // 方便排查问题，生产环境可改为日志记录
            return null;
        }
    }
}