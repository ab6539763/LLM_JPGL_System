package com.aitrain.platform.auth.infrastructure.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置属性。
 */
@Data
@Component
@ConfigurationProperties(prefix = "platform.jwt")
public class JwtProperties {

    /** 签名密钥（生产环境通过环境变量注入） */
    private String secret = "ai-training-platform-jwt-secret-key-change-in-production-2026";

    /** Access Token 有效期（秒），默认 2 小时 */
    private long accessTokenExpiration = 7200;

    /** Refresh Token 有效期（秒），默认 7 天 */
    private long refreshTokenExpiration = 604800;
}
