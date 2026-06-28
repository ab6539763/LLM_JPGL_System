package com.aitrain.platform.common.domain.event;

import lombok.Data;

import java.time.Instant;
import java.util.UUID;

/**
 * 领域事件基类（CloudEvents 风格）。
 */
@Data
public abstract class DomainEvent {

    private String id = UUID.randomUUID().toString();
    private String type;
    private String source;
    private Instant time = Instant.now();
    private Long tenantId;
    private String traceId;
}
