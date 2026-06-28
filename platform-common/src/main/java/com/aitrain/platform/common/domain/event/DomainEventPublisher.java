package com.aitrain.platform.common.domain.event;

/**
 * 领域事件发布接口。
 */
public interface DomainEventPublisher {

    void publish(DomainEvent event);
}
