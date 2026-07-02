package com.aitrain.platform.bi.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class EventFactVO {
    private Long id;
    private String eventId;
    private String eventType;
    private Instant eventTime;
    private String source;
    private String bizRefType;
    private Long bizRefId;
    private BigDecimal amount;
    private String idempotentKey;
}
