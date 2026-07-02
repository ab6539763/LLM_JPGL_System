package com.aitrain.platform.bi.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "event_fact", schema = "bi")
public class EventFact extends BaseEntity {
    private String eventId;
    private String eventType;
    private Instant eventTime;
    private String source;
    private String traceId;
    private String bizRefType;
    private Long bizRefId;
    private BigDecimal amount;
    private String payload;
    private String idempotentKey;
}
