package com.aitrain.platform.common.domain.event.integration;

import com.aitrain.platform.common.domain.event.DomainEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 收入确认事件（课消后财务确认）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RevenueRecognizedEvent extends DomainEvent {

    private Long revenueRecordId;
    private Long consumptionId;
    private Long studentId;
    private BigDecimal recognizedAmount;
    private String accountingPeriod;
    private String idempotentKey;

    public RevenueRecognizedEvent() {
        setType("revenue.recognized");
        setSource("finance-service");
    }
}
