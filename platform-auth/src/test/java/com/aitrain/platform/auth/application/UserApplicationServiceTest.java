package com.aitrain.platform.auth.application;

import com.aitrain.platform.auth.domain.entity.SysUser;
import com.aitrain.platform.auth.infrastructure.mapper.SysUserMapper;
import com.aitrain.platform.auth.interfaces.dto.CreateUserRequest;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserApplicationServiceTest {

    @Mock
    private SysUserMapper sysUserMapper;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void listUsers_returnsPage() {
        SysUser user = new SysUser();
        user.setUsername("admin");
        Page<SysUser> page = new Page<>(1, 20);
        page.setRecords(List.of(user));
        page.setTotal(1);
        when(sysUserMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        assertThat(service.listUsers(1, 20, null).getTotal()).isEqualTo(1);
    }

    @Test
    void getUser_notFound() {
        when(sysUserMapper.selectById(99L)).thenReturn(null);
        assertThatThrownBy(() -> service.getUser(99L))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void createUser_duplicateUsername() {
        when(sysUserMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("admin");
        request.setPassword("pwd");

        assertThatThrownBy(() -> service.createUser(request))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void createUser_success() {
        when(sysUserMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(passwordEncoder.encode("pwd")).thenReturn("hash");
        when(sysUserMapper.insert(any(SysUser.class))).thenAnswer(inv -> {
            SysUser u = inv.getArgument(0);
            u.setId(1L);
            return 1;
        });

        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("newuser");
        request.setPassword("pwd");
        request.setRealName("新用户");

        assertThat(service.createUser(request).getUsername()).isEqualTo("newuser");
    }
}
