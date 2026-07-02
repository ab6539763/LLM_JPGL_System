package com.aitrain.platform.crm.application;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.crm.domain.entity.Channel;
import com.aitrain.platform.crm.domain.entity.Lead;
import com.aitrain.platform.crm.domain.service.LeadDomainService;
import com.aitrain.platform.crm.infrastructure.mapper.ChannelMapper;
import com.aitrain.platform.crm.infrastructure.mapper.LeadMapper;
import com.aitrain.platform.crm.interfaces.dto.CreateLeadRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeadApplicationServiceTest {

    @Mock
    private LeadMapper leadMapper;
    @Mock
    private ChannelMapper channelMapper;
    @Mock
    private LeadDomainService leadDomainService;
    @Mock
    private DomainEventPublisher eventPublisher;
    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private LeadApplicationService service;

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
    void listLeads_returnsPagedResult() {
        Lead lead = new Lead();
        lead.setId(1L);
        lead.setName("张三");
        lead.setChannelId(10001L);

        Page<Lead> page = new Page<>(1, 20);
        page.setRecords(List.of(lead));
        page.setTotal(1);
        when(leadMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        Channel channel = new Channel();
        channel.setId(10001L);
        channel.setChannelName("抖音");
        when(channelMapper.selectBatchIds(anyList())).thenReturn(List.of(channel));

        var result = service.listLeads(1, 20, null, null, null);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getList().get(0).getChannelName()).isEqualTo("抖音");
    }

    @Test
    void createLead_channelNotFound() {
        CreateLeadRequest request = new CreateLeadRequest();
        request.setName("李四");
        request.setMobile("13900002222");
        request.setChannelId(999L);

        when(leadDomainService.hashMobile(anyString())).thenReturn("hash");
        when(channelMapper.selectById(999L)).thenReturn(null);

        assertThatThrownBy(() -> service.createLead(request))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void createLead_success() {
        CreateLeadRequest request = new CreateLeadRequest();
        request.setName("王五");
        request.setMobile("13900003333");
        request.setChannelId(10001L);
        request.setAssignToMe(true);

        when(leadDomainService.hashMobile(anyString())).thenReturn("hash");
        when(channelMapper.selectById(10001L)).thenReturn(new Channel());
        when(jdbcTemplate.queryForObject(anyString(), eq(Integer.class), anyLong())).thenReturn(7);
        when(leadMapper.insert(any(Lead.class))).thenAnswer(inv -> {
            Lead l = inv.getArgument(0);
            l.setId(50L);
            return 1;
        });
        when(leadMapper.selectById(50L)).thenAnswer(inv -> {
            Lead l = new Lead();
            l.setId(50L);
            l.setName("王五");
            l.setChannelId(10001L);
            return l;
        });
        when(channelMapper.selectById(10001L)).thenReturn(channelWithName("抖音"));

        var vo = service.createLead(request);

        assertThat(vo.getName()).isEqualTo("王五");
        verify(eventPublisher).publish(any());
    }

    @Test
    void getLead_notFound() {
        when(leadMapper.selectById(99L)).thenReturn(null);
        assertThatThrownBy(() -> service.getLead(99L))
                .isInstanceOf(BusinessException.class);
    }

    private Channel channelWithName(String name) {
        Channel channel = new Channel();
        channel.setId(10001L);
        channel.setChannelName(name);
        return channel;
    }
}
