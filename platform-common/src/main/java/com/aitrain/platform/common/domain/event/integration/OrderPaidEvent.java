package com.aitrain.platform.common.domain.event.integration;

import com.aitrain.platform.common.domain.event.DomainEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 报名成交事件（跨模块集成契约）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderPaidEvent extends DomainEvent {

    private Long orderId;
    private String orderNo;
    private Long customerId;
    private Long leadId;
    private Long courseId;
    private String courseName;
    private BigDecimal amount;

    public OrderPaidEvent() {
        setType("order.paid");
        setSource("crm-service");
    }
}
