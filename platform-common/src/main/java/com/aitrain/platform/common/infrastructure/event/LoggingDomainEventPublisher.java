package com.aitrain.platform.common.infrastructure.event;

import com.aitrain.platform.common.domain.event.DomainEvent;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.common.util.TraceIdUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

/**
 * 无 RabbitMQ 时的本地事件发布器（日志记录，便于开发环境调试）。
 */
@Slf4j
@Component
@ConditionalOnMissingBean(DomainEventPublisher.class)
public class LoggingDomainEventPublisher implements DomainEventPublisher {

    @Override
    public void publish(DomainEvent event) {
        event.setTenantId(TenantContext.getTenantId());
        event.setTraceId(TraceIdUtils.getTraceId());
        log.info("[领域事件] type={}, id={}, tenantId={}, data={}",
                event.getType(), event.getId(), event.getTenantId(), event);
    }
}
