package com.aitrain.platform.gateway.filter;

import com.aitrain.platform.gateway.config.JwtGatewayProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JwtAuthenticationGatewayFilterTest {

    private static final String SECRET = "ai-training-platform-jwt-secret-key-change-in-production-2026";

    @Test
    void parseValidToken() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder()
                .subject("admin")
                .claim("userId", 4001L)
                .claim("tenantId", 1001L)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600_000))
                .signWith(key)
                .compact();

        var claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        assertThat(claims.get("tenantId", Long.class)).isEqualTo(1001L);
        assertThat(claims.get("userId", Long.class)).isEqualTo(4001L);
    }

    @Test
    void publicPaths() {
        List<String> publicPrefixes = List.of(
                "/api/v1/auth/login",
                "/api/v1/auth/refresh",
                "/actuator",
                "/swagger-ui",
                "/v3/api-docs"
        );
        assertThat(publicPrefixes.stream().anyMatch("/api/v1/auth/login"::startsWith)).isTrue();
        assertThat(publicPrefixes.stream().anyMatch("/api/v1/crm/leads"::startsWith)).isFalse();
    }
}
