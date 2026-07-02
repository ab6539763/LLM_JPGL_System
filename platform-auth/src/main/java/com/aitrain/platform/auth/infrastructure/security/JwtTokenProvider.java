package com.aitrain.platform.auth.infrastructure.security;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * JWT 令牌生成与解析工具。
 */
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final JwtProperties jwtProperties;

    public String generateAccessToken(Long userId, Long tenantId, String username, List<String> permissions) {
        return buildToken(userId, tenantId, username, permissions, jwtProperties.getAccessTokenExpiration());
    }

    public String generateRefreshToken(Long userId, Long tenantId, String username) {
        return buildToken(userId, tenantId, username, List.of(), jwtProperties.getRefreshTokenExpiration());
    }

    private String buildToken(Long userId, Long tenantId, String username,
                            List<String> permissions, long expirationSeconds) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationSeconds * 1000);
        return Jwts.builder()
                .subject(username)
                .claims(Map.of(
                        "userId", userId,
                        "tenantId", tenantId,
                        "permissions", permissions
                ))
                .issuedAt(now)
                .expiration(expiry)
                .signWith(getSigningKey())
                .compact();
    }

    public Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException ex) {
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED);
        } catch (Exception ex) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }
    }

    public Long getUserId(Claims claims) {
        return claims.get("userId", Long.class);
    }

    public Long getTenantId(Claims claims) {
        return claims.get("tenantId", Long.class);
    }

    @SuppressWarnings("unchecked")
    public List<String> getPermissions(Claims claims) {
        return claims.get("permissions", List.class);
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
