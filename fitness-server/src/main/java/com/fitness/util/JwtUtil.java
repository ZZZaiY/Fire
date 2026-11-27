package com.fitness.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.UUID;

/**
 * JWT 工具（jjwt 0.12.6 API）。
 * 载荷：userId / role / ver / jti / exp，有效期 7 天。
 */
@Component
public class JwtUtil {

    /** HS256 要求密钥不少于 32 字节，配置过短时用 SHA-256 派生，避免启动后运行期抛 WeakKeyException */
    @Value("${fitness.jwt.secret:change-me-in-production-2026-fitness-system}")
    private String secret;

    @Value("${fitness.jwt.expire:604800000}")
    private long expireMs;

    private SecretKey key() {
        byte[] raw = secret.getBytes(StandardCharsets.UTF_8);
        if (raw.length < 32) {
            try {
                raw = MessageDigest.getInstance("SHA-256").digest(raw);
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException("SHA-256 不可用", e);
            }
        }
        return Keys.hmacShaKeyFor(raw);
    }

    /**
     * 生成 Token
     *
     * @param userId 用户ID
     * @param role   STUDENT / TEACHER
     * @param ver    Token 版本号
     */
    public String createToken(Long userId, String role, Integer ver) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("role", role)
                .claim("ver", ver)
                .id(UUID.randomUUID().toString())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expireMs))
                .signWith(key(), Jwts.SIG.HS256)
                .compact();
    }

    /**
     * 解析并校验签名/有效期，失败抛出 JwtException
     */
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Long getUserId(Claims claims) {
        return Long.valueOf(claims.getSubject());
    }

    public String getRole(Claims claims) {
        return claims.get("role", String.class);
    }

    public Integer getVer(Claims claims) {
        Object ver = claims.get("ver");
        return ver == null ? 1 : ((Number) ver).intValue();
    }

    public long getExpireMs() {
        return expireMs;
    }
}
