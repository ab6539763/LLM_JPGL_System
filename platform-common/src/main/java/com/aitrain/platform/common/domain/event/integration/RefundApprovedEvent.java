package com.aitrain.platform.common.domain.event.integration;

import com.aitrain.platform.common.domain.event.DomainEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 退费审批通过事件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RefundApprovedEvent extends DomainEvent {

    private Long refundRequestId;
    private String refundNo;
    private Long studentId;
    private Long orderId;
    private BigDecimal approvedAmount;

    public RefundApprovedEvent() {
        setType("refund.approved");
        setSource("finance-service");
    }
}
