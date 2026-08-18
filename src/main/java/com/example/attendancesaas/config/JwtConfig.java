package com.example.attendancesaas.config;

import com.example.attendancesaas.common.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

/**
 * 将 yml / .env 中的 jwt.secret 注入 JwtUtil，使密钥可通过配置统一管理
 * （而非只能依赖 OS 环境变量）。
 */
@Configuration
public class JwtConfig {

    @Value("${jwt.secret}")
    private String secret;

    @PostConstruct
    public void init() {
        JwtUtil.setSecret(secret);
    }
}
