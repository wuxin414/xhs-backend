package com.xhs.common.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    //用来给 token 签名用
    private SecretKey secretKey;

    //项目启动是自动执行 init() 一次
    @PostConstruct
    public void init() {
        // 用 HMAC-SHA256
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 Token
     * @param userId 用户ID
     * @param username 用户名
     * @return JWT
     */
    public String generateToken(Long userId, String username) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(userId))  //标准字段，存用户 ID
                .claim("username", username)   //自定义键值对，存用户名
                .issuedAt(now)    //签发时间
                .expiration(new Date(now.getTime() + expirationMs))  //过期时间
                .signWith(secretKey)  //用密钥签名
                .compact();  //压缩成字符串
    }

    /**
     * 解析 Token，获取 Claims
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)  //用同一个密钥校验签名
                .build()
                .parseSignedClaims(token)  //解析并拿到签名
                .getPayload();  //拿到payload（所有数据）
    }
    /*
      只要签名不对、过期、格式错，直接抛异常。
      返回的 Claims 就是一个 Map，包含：
      sub → userId
      username → 你存的用户名
      iat、exp → 签发 / 过期时间
     */

    /**
     * 从 Token 取 userId
     */
    public Long getUserId(String token) {
        Claims claims = parseToken(token);
        return Long.parseLong(claims.getSubject());
    }

    /**
     * 从 Token 取 username
     */
    public String getUsername(String token) {
        Claims claims = parseToken(token);
        return claims.get("username", String.class);
    }

    /**
     * 校验 Token 是否有效（没过期、签名正确）
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // 签名错误、过期、格式错误等
            return false;
        }
    }
}