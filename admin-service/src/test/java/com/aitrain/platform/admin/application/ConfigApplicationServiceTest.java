package com.aitrain.platform.admin.application;

import com.aitrain.platform.admin.domain.entity.SysConfig;
import com.aitrain.platform.admin.infrastructure.mapper.SysConfigMapper;
import com.aitrain.platform.admin.interfaces.dto.UpdateConfigRequest;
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
class ConfigApplicationServiceTest {

    @Mock
    private SysConfigMapper configMapper;

    @InjectMocks
    private ConfigApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void listConfigs_returnsMappedList() {
        SysConfig config = new SysConfig();
        config.setId(1L);
        config.setConfigKey("lead.recycle.days");
        config.setConfigValue("7");
        when(configMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(config));

        assertThat(service.listConfigs()).hasSize(1)
                .first()
                .extracting("configKey")
                .isEqualTo("lead.recycle.days");
    }

    @Test
    void getByKey_notFound() {
        when(configMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        assertThatThrownBy(() -> service.getByKey("missing.key"))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void update_existingConfig() {
        SysConfig config = new SysConfig();
        config.setId(1L);
        config.setConfigKey("lead.recycle.days");
        config.setConfigValue("7");
        when(configMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(config);

        UpdateConfigRequest request = new UpdateConfigRequest();
        request.setConfigValue("14");

        var vo = service.update("lead.recycle.days", request);

        assertThat(vo.getConfigValue()).isEqualTo("14");
        verify(configMapper).updateById(config);
    }

    @Test
    void update_createsWhenMissing() {
        when(configMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(configMapper.insert(any(SysConfig.class))).thenAnswer(inv -> {
            SysConfig c = inv.getArgument(0);
            c.setId(2L);
            return 1;
        });

        UpdateConfigRequest request = new UpdateConfigRequest();
        request.setConfigValue("14");

        var vo = service.update("new.key", request);

        assertThat(vo.getConfigValue()).isEqualTo("14");
        verify(configMapper).insert(any(SysConfig.class));
    }
}
