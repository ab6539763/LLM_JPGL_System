package com.aitrain.platform.auth.infrastructure.security;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JwtTokenProviderTest {

    @Test
    void shouldGenerateAndParseToken() {
        JwtProperties properties = new JwtProperties();
        JwtTokenProvider provider = new JwtTokenProvider(properties);

        String token = provider.generateAccessToken(1L, 1001L, "admin", List.of("auth:user:list"));
        assertNotNull(token);

        var claims = provider.parseToken(token);
        assertEquals("admin", claims.getSubject());
        assertEquals(1L, provider.getUserId(claims));
        assertEquals(1001L, provider.getTenantId(claims));
    }
}
