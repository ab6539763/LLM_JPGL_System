package com.aitrain.platform.common.infrastructure.event;

import com.aitrain.platform.common.domain.event.DomainEvent;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.common.util.TraceIdUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ 领域事件发布实现。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnBean(RabbitTemplate.class)
public class RabbitDomainEventPublisher implements DomainEventPublisher {

    public static final String EXCHANGE = "platform.events.topic";

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void publish(DomainEvent event) {
        event.setTenantId(TenantContext.getTenantId());
        event.setTraceId(TraceIdUtils.getTraceId());
        String routingKey = event.getType();
        log.info("发布领域事件: type={}, id={}", event.getType(), event.getId());
        rabbitTemplate.convertAndSend(EXCHANGE, routingKey, event);
    }
}
