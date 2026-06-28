package com.aitrain.platform.auth.infrastructure.security;

import com.aitrain.platform.auth.domain.entity.SysPermission;
import com.aitrain.platform.auth.domain.entity.SysRole;
import com.aitrain.platform.auth.domain.entity.SysUser;
import com.aitrain.platform.common.datascope.DataScopeContext;
import com.aitrain.platform.common.datascope.DataScopeType;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Spring Security 用户详情封装。
 */
@Getter
public class LoginUser implements UserDetails {

    private final SysUser user;
    private final List<SysRole> roles;
    private final List<SysPermission> permissions;
    private final DataScopeContext dataScopeContext;

    public LoginUser(SysUser user, List<SysRole> roles, List<SysPermission> permissions) {
        this.user = user;
        this.roles = roles;
        this.permissions = permissions;
        this.dataScopeContext = resolveDataScope(roles, user);
    }

    private DataScopeContext resolveDataScope(List<SysRole> roles, SysUser user) {
        boolean isAdmin = roles.stream().anyMatch(r -> "SUPER_ADMIN".equals(r.getRoleCode()));
        if (isAdmin) {
            return DataScopeContext.all();
        }
        String scope = roles.isEmpty() ? "SELF" : roles.get(0).getDataScope();
        DataScopeType type = DataScopeType.valueOf(scope);
        return DataScopeContext.builder()
                .scopeType(type)
                .campusId(user.getCampusId())
                .deptId(user.getDeptId())
                .build();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> roleAuthorities = roles.stream()
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r.getRoleCode()))
                .collect(Collectors.toList());
        List<SimpleGrantedAuthority> permAuthorities = permissions.stream()
                .map(p -> new SimpleGrantedAuthority(p.getPermCode()))
                .collect(Collectors.toList());
        return Stream.concat(roleAuthorities.stream(), permAuthorities.stream()).collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        return user.getPasswordHash();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return user.getStatus() != null && user.getStatus() == 1;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return user.getStatus() != null && user.getStatus() == 1;
    }

    public Long getUserId() {
        return user.getId();
    }

    public Long getTenantId() {
        return user.getTenantId();
    }
}
