package com.aitrain.platform.auth.interfaces.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 登录响应。
 */
@Data
@Builder
public class LoginResponse {

    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private long expiresIn;
    private Long userId;
    private Long tenantId;
    private String username;
    private String realName;
    private List<String> roles;
    private List<String> permissions;
}
