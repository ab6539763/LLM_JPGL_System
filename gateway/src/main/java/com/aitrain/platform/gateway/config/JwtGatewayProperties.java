package com.aitrain.platform.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "platform.jwt")
public class JwtGatewayProperties {
    private String secret = "ai-training-platform-jwt-secret-key-change-in-production-2026";
}
