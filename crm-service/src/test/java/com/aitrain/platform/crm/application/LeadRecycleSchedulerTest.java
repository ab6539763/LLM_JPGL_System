package com.aitrain.platform.crm.application;

import com.aitrain.platform.crm.domain.entity.Lead;
import com.aitrain.platform.crm.domain.enums.PoolType;
import com.aitrain.platform.crm.domain.service.LeadDomainService;
import com.aitrain.platform.crm.infrastructure.mapper.LeadMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeadRecycleSchedulerTest {

    @Mock
    private LeadMapper leadMapper;
    @Mock
    private LeadDomainService leadDomainService;
    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private LeadRecycleScheduler scheduler;

    @Test
    void recycleOverdueLeads_releasesToPublic() {
        when(jdbcTemplate.queryForList(anyString(), eq(Long.class))).thenReturn(List.of(1001L));

        Lead lead = new Lead();
        lead.setId(1L);
        lead.setPoolType(PoolType.PRIVATE.name());
        lead.setRecycleAt(LocalDateTime.now().minusDays(1));
        when(leadMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(lead));

        scheduler.recycleOverdueLeads();

        verify(leadDomainService).releaseToPublic(lead);
        verify(leadMapper).updateById(lead);
    }

    @Test
    void recycleOverdueLeads_noOverdue() {
        when(jdbcTemplate.queryForList(anyString(), eq(Long.class))).thenReturn(List.of(1001L));
        when(leadMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        scheduler.recycleOverdueLeads();

        verify(leadDomainService, never()).releaseToPublic(any());
    }
}
