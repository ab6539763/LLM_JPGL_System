package com.aitrain.platform.auth.application;

import com.aitrain.platform.auth.domain.entity.Campus;
import com.aitrain.platform.auth.domain.entity.SysRole;
import com.aitrain.platform.auth.infrastructure.mapper.CampusMapper;
import com.aitrain.platform.auth.infrastructure.mapper.SysRoleMapper;
import com.aitrain.platform.auth.interfaces.dto.CreateCampusRequest;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrgApplicationServiceTest {

    @Mock
    private CampusMapper campusMapper;
    @Mock
    private SysRoleMapper sysRoleMapper;

    @InjectMocks
    private OrgApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void listCampuses() {
        Campus campus = new Campus();
        campus.setId(1L);
        campus.setCampusCode("BJ01");
        campus.setCampusName("北京校区");
        when(campusMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(campus));

        assertThat(service.listCampuses()).hasSize(1);
    }

    @Test
    void createCampus() {
        when(campusMapper.insert(any(Campus.class))).thenAnswer(inv -> {
            Campus c = inv.getArgument(0);
            c.setId(2L);
            return 1;
        });

        CreateCampusRequest request = new CreateCampusRequest();
        request.setCampusCode("SH01");
        request.setCampusName("上海校区");
        request.setAddress("浦东新区");

        var vo = service.createCampus(request);

        assertThat(vo.getCampusName()).isEqualTo("上海校区");
    }

    @Test
    void listRoles() {
        SysRole role = new SysRole();
        role.setId(1L);
        role.setRoleCode("ADMIN");
        role.setRoleName("管理员");
        when(sysRoleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(role));

        assertThat(service.listRoles()).hasSize(1);
    }

    @Test
    void getRole_notFound() {
        when(sysRoleMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> service.getRole(99L)).isInstanceOf(BusinessException.class);
    }

    @Test
    void getRole_success() {
        SysRole role = new SysRole();
        role.setId(1L);
        role.setRoleCode("TEACHER");
        when(sysRoleMapper.selectById(1L)).thenReturn(role);

        assertThat(service.getRole(1L).getRoleCode()).isEqualTo("TEACHER");
    }
}
