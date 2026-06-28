package com.aitrain.platform.auth.application;

import com.aitrain.platform.auth.domain.entity.SysPermission;
import com.aitrain.platform.auth.domain.entity.SysRole;
import com.aitrain.platform.auth.domain.entity.SysUser;
import com.aitrain.platform.auth.domain.entity.Tenant;
import com.aitrain.platform.auth.infrastructure.mapper.SysPermissionMapper;
import com.aitrain.platform.auth.infrastructure.mapper.SysRoleMapper;
import com.aitrain.platform.auth.infrastructure.mapper.SysUserMapper;
import com.aitrain.platform.auth.infrastructure.mapper.TenantMapper;
import com.aitrain.platform.auth.infrastructure.security.JwtProperties;
import com.aitrain.platform.auth.infrastructure.security.JwtTokenProvider;
import com.aitrain.platform.auth.infrastructure.security.LoginUser;
import com.aitrain.platform.auth.infrastructure.security.PlatformUserDetailsService;
import com.aitrain.platform.auth.interfaces.dto.LoginRequest;
import com.aitrain.platform.auth.interfaces.dto.LoginResponse;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 认证应用服务。
 */
@Service
@RequiredArgsConstructor
public class AuthApplicationService {

    private final TenantMapper tenantMapper;
    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysPermissionMapper sysPermissionMapper;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final PlatformUserDetailsService userDetailsService;

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Tenant tenant = tenantMapper.selectOne(new LambdaQueryWrapper<Tenant>()
                .eq(Tenant::getTenantCode, request.getTenantCode())
                .eq(Tenant::getDeleted, 0));
        if (tenant == null || tenant.getStatus() == null || tenant.getStatus() != 1) {
            throw new BusinessException(ErrorCode.TENANT_NOT_FOUND);
        }

        TenantContext.setTenantId(tenant.getId());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();

        SysUser user = loginUser.getUser();
        user.setLastLoginAt(LocalDateTime.now());
        sysUserMapper.updateById(user);

        List<String> roleCodes = loginUser.getRoles().stream()
                .map(SysRole::getRoleCode).collect(Collectors.toList());
        List<String> permCodes = loginUser.getPermissions().stream()
                .map(SysPermission::getPermCode).collect(Collectors.toList());

        String accessToken = jwtTokenProvider.generateAccessToken(
                user.getId(), tenant.getId(), user.getUsername(), permCodes);
        String refreshToken = jwtTokenProvider.generateRefreshToken(
                user.getId(), tenant.getId(), user.getUsername());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtProperties.getAccessTokenExpiration())
                .userId(user.getId())
                .tenantId(tenant.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .roles(roleCodes)
                .permissions(permCodes)
                .build();
    }

    public LoginResponse refresh(String refreshToken) {
        Claims claims = jwtTokenProvider.parseToken(refreshToken);
        Long userId = jwtTokenProvider.getUserId(claims);
        Long tenantId = jwtTokenProvider.getTenantId(claims);
        String username = claims.getSubject();

        TenantContext.setTenantId(tenantId);
        LoginUser loginUser = userDetailsService.loadUserById(userId);
        List<String> permCodes = loginUser.getPermissions().stream()
                .map(SysPermission::getPermCode).collect(Collectors.toList());
        List<String> roleCodes = loginUser.getRoles().stream()
                .map(SysRole::getRoleCode).collect(Collectors.toList());

        String newAccessToken = jwtTokenProvider.generateAccessToken(userId, tenantId, username, permCodes);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(userId, tenantId, username);

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtProperties.getAccessTokenExpiration())
                .userId(userId)
                .tenantId(tenantId)
                .username(username)
                .realName(loginUser.getUser().getRealName())
                .roles(roleCodes)
                .permissions(permCodes)
                .build();
    }
}
