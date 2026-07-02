package com.aitrain.platform.admin.application;

import com.aitrain.platform.admin.domain.entity.AdminTenant;
import com.aitrain.platform.admin.infrastructure.mapper.AdminTenantMapper;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TenantApplicationServiceTest {

    @Mock
    private AdminTenantMapper tenantMapper;

    @InjectMocks
    private TenantApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void getCurrent_returnsTenant() {
        AdminTenant tenant = new AdminTenant();
        tenant.setId(1001L);
        tenant.setTenantCode("demo");
        tenant.setTenantName("演示租户");
        when(tenantMapper.selectById(1001L)).thenReturn(tenant);

        var vo = service.getCurrent();

        assertThat(vo.getTenantCode()).isEqualTo("demo");
    }

    @Test
    void getCurrent_notFound() {
        when(tenantMapper.selectById(1001L)).thenReturn(null);
        assertThatThrownBy(() -> service.getCurrent())
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void listAll_returnsTenants() {
        AdminTenant tenant = new AdminTenant();
        tenant.setTenantCode("demo");
        when(tenantMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(tenant));

        assertThat(service.listAll()).hasSize(1);
    }
}
