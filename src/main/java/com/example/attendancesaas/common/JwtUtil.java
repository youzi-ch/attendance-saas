package com.example.attendancesaas.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具：签发/解析。Token 内携带 userId / tenantId / role。
 * 密钥优先取自环境变量 JWT_SECRET，缺失时使用开发默认值（上线前务必配置）。
 */
public class JwtUtil {

    private static volatile String SECRET = System.getenv().getOrDefault(
            "JWT_SECRET", "attendance-saas-dev-secret-key-2026-please-change");

    /** 由 JwtConfig 在 Spring 启动时注入（支持 yml / .env 配置），覆盖默认值 */
    public static void setSecret(String secret) {
        if (secret != null && !secret.isBlank()) {
            SECRET = secret;
        }
    }
    private static final long EXPIRE_MILLIS = 2 * 60 * 60 * 1000L; // 2h

    private static SecretKey key() {
        // HMAC-SHA256 要求密钥 >= 32 字节
        return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    public static String generate(Long userId, Long tenantId, String role) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("tenantId", tenantId)
                .claim("role", role)
                .issuedAt(new Date(now))
                .expiration(new Date(now + EXPIRE_MILLIS))
                .signWith(key())
                .compact();
    }

    public static Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public static Long getUserId(Claims claims) {
        return Long.valueOf(claims.getSubject());
    }

    public static Long getTenantId(Claims claims) {
        return claims.get("tenantId", Long.class);
    }

    public static String getRole(Claims claims) {
        return claims.get("role", String.class);
    }
}
