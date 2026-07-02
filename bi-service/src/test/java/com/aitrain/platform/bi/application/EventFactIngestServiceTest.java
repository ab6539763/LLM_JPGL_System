package com.aitrain.platform.bi.application;

import com.aitrain.platform.bi.domain.entity.EventFact;
import com.aitrain.platform.bi.infrastructure.mapper.EventFactMapper;
import com.aitrain.platform.common.domain.event.integration.OrderPaidEvent;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventFactIngestServiceTest {

    @Mock
    private EventFactMapper eventFactMapper;
    @Mock
    private com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @InjectMocks
    private EventFactIngestService ingestService;

    @Test
    void ingest_idempotent() throws Exception {
        OrderPaidEvent event = new OrderPaidEvent();
        event.setTenantId(1001L);
        event.setOrderId(10L);
        event.setAmount(new BigDecimal("19800"));

        when(eventFactMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        ingestService.ingest(event, "ORDER", 10L, event.getAmount(), "order.paid:10");

        verify(eventFactMapper, never()).insert(any(EventFact.class));
    }

    @Test
    void ingest_success() throws Exception {
        OrderPaidEvent event = new OrderPaidEvent();
        event.setTenantId(1001L);
        event.setOrderId(10L);
        event.setAmount(new BigDecimal("19800"));

        when(eventFactMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        ingestService.ingest(event, "ORDER", 10L, event.getAmount(), "order.paid:10");

        verify(eventFactMapper).insert(any(EventFact.class));
    }
}
