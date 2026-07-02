package com.aitrain.platform.common.domain.event.integration;

import com.aitrain.platform.common.domain.event.DomainEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 退费申请提交事件（触发审批待办）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RefundAppliedEvent extends DomainEvent {

    private Long refundRequestId;
    private String refundNo;
    private Long studentId;
    private Long orderId;
    private BigDecimal calculatedAmount;

    public RefundAppliedEvent() {
        setType("refund.applied");
        setSource("finance-service");
    }
}
