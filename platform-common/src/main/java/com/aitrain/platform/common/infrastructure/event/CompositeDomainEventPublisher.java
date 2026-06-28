package com.aitrain.platform.common.infrastructure.event;

import com.aitrain.platform.common.domain.event.DomainEvent;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.common.util.TraceIdUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * 领域事件发布器：本地 Spring 事件 + 可选 RabbitMQ 投递。
 */
@Slf4j
@Primary
@Component
@RequiredArgsConstructor
public class CompositeDomainEventPublisher implements DomainEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;
    private final ObjectProvider<RabbitTemplate> rabbitTemplateProvider;

    @Override
    public void publish(DomainEvent event) {
        event.setTenantId(TenantContext.getTenantId());
        event.setTraceId(TraceIdUtils.getTraceId());
        log.info("发布领域事件: type={}, id={}, tenantId={}", event.getType(), event.getId(), event.getTenantId());
        applicationEventPublisher.publishEvent(event);
        RabbitTemplate rabbitTemplate = rabbitTemplateProvider.getIfAvailable();
        if (rabbitTemplate != null) {
            rabbitTemplate.convertAndSend(DomainEventConstants.EXCHANGE, event.getType(), event);
        }
    }
}
