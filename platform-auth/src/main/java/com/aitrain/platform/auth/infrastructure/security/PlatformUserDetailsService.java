package com.aitrain.platform.auth.infrastructure.security;

import com.aitrain.platform.auth.domain.entity.SysPermission;
import com.aitrain.platform.auth.domain.entity.SysRole;
import com.aitrain.platform.auth.domain.entity.SysUser;
import com.aitrain.platform.auth.infrastructure.mapper.SysPermissionMapper;
import com.aitrain.platform.auth.infrastructure.mapper.SysRoleMapper;
import com.aitrain.platform.auth.infrastructure.mapper.SysUserMapper;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 平台用户详情加载服务。
 */
@Service
@RequiredArgsConstructor
public class PlatformUserDetailsService implements UserDetailsService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysPermissionMapper sysPermissionMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(ErrorCode.TENANT_REQUIRED);
        }

        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getTenantId, tenantId)
                .eq(SysUser::getUsername, username)
                .eq(SysUser::getDeleted, 0));

        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }

        List<SysRole> roles = sysRoleMapper.selectByUserId(user.getId());
        List<SysPermission> permissions = sysPermissionMapper.selectByUserId(user.getId());
        return new LoginUser(user, roles, permissions);
    }

    public LoginUser loadUserById(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        List<SysRole> roles = sysRoleMapper.selectByUserId(user.getId());
        List<SysPermission> permissions = sysPermissionMapper.selectByUserId(user.getId());
        return new LoginUser(user, roles, permissions);
    }
}
