package com.aitrain.platform.crm.application;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.crm.domain.entity.Channel;
import com.aitrain.platform.crm.domain.entity.ScrmTouchpoint;
import com.aitrain.platform.crm.domain.service.ComplianceCheckService;
import com.aitrain.platform.crm.infrastructure.mapper.ChannelMapper;
import com.aitrain.platform.crm.infrastructure.mapper.ScrmTouchpointMapper;
import com.aitrain.platform.crm.interfaces.dto.CreateChannelRequest;
import com.aitrain.platform.crm.interfaces.dto.CreateScrmTouchpointRequest;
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
class ChannelApplicationServiceTest {

    @Mock
    private ChannelMapper channelMapper;
    @Mock
    private ScrmTouchpointMapper scrmTouchpointMapper;
    @Mock
    private ComplianceCheckService complianceCheckService;

    @InjectMocks
    private ChannelApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
        TenantContext.setUserId(3001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void listChannels_returnsList() {
        Channel channel = new Channel();
        channel.setChannelCode("douyin");
        when(channelMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(channel));

        assertThat(service.listChannels()).hasSize(1);
    }

    @Test
    void createChannel_duplicateCode() {
        when(channelMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);
        CreateChannelRequest request = new CreateChannelRequest();
        request.setChannelCode("douyin");
        assertThatThrownBy(() -> service.createChannel(request))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void createTouchpoint_checksCompliance() {
        CreateScrmTouchpointRequest request = new CreateScrmTouchpointRequest();
        request.setLeadId(1L);
        request.setTouchType("WECHAT");
        request.setContent("正常内容");

        service.createTouchpoint(request);

        verify(complianceCheckService).checkContent("FOLLOW_NOTE", "正常内容");
        verify(scrmTouchpointMapper).insert(any(ScrmTouchpoint.class));
    }
}
