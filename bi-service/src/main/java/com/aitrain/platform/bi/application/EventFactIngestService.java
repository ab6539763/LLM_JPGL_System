package com.aitrain.platform.bi.application;

import com.aitrain.platform.bi.domain.entity.EventFact;
import com.aitrain.platform.bi.infrastructure.mapper.EventFactMapper;
import com.aitrain.platform.common.domain.event.DomainEvent;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventFactIngestService {

    private final EventFactMapper eventFactMapper;
    private final ObjectMapper objectMapper;

    @Transactional
    public void ingest(DomainEvent event, String bizRefType, Long bizRefId, BigDecimal amount, String idempotentKey) {
        Long tenantId = event.getTenantId();
        if (tenantId == null) {
            return;
        }
        String key = idempotentKey != null ? idempotentKey : event.getType() + ":" + event.getId();
        Long exists = eventFactMapper.selectCount(new LambdaQueryWrapper<EventFact>()
                .eq(EventFact::getTenantId, tenantId)
                .eq(EventFact::getIdempotentKey, key)
                .eq(EventFact::getDeleted, 0));
        if (exists > 0) {
            return;
        }

        EventFact fact = new EventFact();
        fact.setTenantId(tenantId);
        fact.setEventId(event.getId());
        fact.setEventType(event.getType());
        fact.setEventTime(event.getTime());
        fact.setSource(event.getSource());
        fact.setTraceId(event.getTraceId());
        fact.setBizRefType(bizRefType);
        fact.setBizRefId(bizRefId);
        fact.setAmount(amount);
        fact.setIdempotentKey(key);
        try {
            fact.setPayload(objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            fact.setPayload("{}");
        }
        eventFactMapper.insert(fact);
        log.debug("BI 事件入库: type={}, key={}", event.getType(), key);
    }

    public void withTenant(Long tenantId, Runnable action) {
        TenantContext.setTenantId(tenantId);
        try {
            action.run();
        } finally {
            TenantContext.clear();
        }
    }
}
