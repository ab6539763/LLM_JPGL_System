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
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthApplicationServiceTest {

    @Mock
    private TenantMapper tenantMapper;
    @Mock
    private SysUserMapper sysUserMapper;
    @Mock
    private SysRoleMapper sysRoleMapper;
    @Mock
    private SysPermissionMapper sysPermissionMapper;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    @Mock
    private JwtProperties jwtProperties;
    @Mock
    private PlatformUserDetailsService userDetailsService;

    @InjectMocks
    private AuthApplicationService service;

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void login_tenantNotFound() {
        when(tenantMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        LoginRequest request = new LoginRequest();
        request.setTenantCode("unknown");
        request.setUsername("admin");
        request.setPassword("pwd");

        assertThatThrownBy(() -> service.login(request))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void login_success() {
        Tenant tenant = new Tenant();
        tenant.setId(1001L);
        tenant.setTenantCode("demo");
        tenant.setStatus(1);
        when(tenantMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(tenant);

        SysUser user = new SysUser();
        user.setId(3001L);
        user.setUsername("admin");
        user.setRealName("管理员");

        SysRole role = new SysRole();
        role.setRoleCode("ADMIN");
        role.setDataScope("ALL");
        SysPermission perm = new SysPermission();
        perm.setPermCode("crm:lead:list");

        LoginUser loginUser = new LoginUser(user, List.of(role), List.of(perm));
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(loginUser);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        when(jwtTokenProvider.generateAccessToken(eq(3001L), eq(1001L), eq("admin"), anyList()))
                .thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken(3001L, 1001L, "admin"))
                .thenReturn("refresh-token");
        when(jwtProperties.getAccessTokenExpiration()).thenReturn(7200L);

        LoginRequest request = new LoginRequest();
        request.setTenantCode("demo");
        request.setUsername("admin");
        request.setPassword("Admin@123456");

        var response = service.login(request);

        assertThat(response.getAccessToken()).isEqualTo("access-token");
        assertThat(response.getPermissions()).contains("crm:lead:list");
        verify(sysUserMapper).updateById(user);
    }
}
