package com.aitrain.platform.finance.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RefundCalculationResult {
    private Long policyId;
    private String policyType;
    private BigDecimal totalPrepaid;
    private BigDecimal totalRecognized;
    private int consumedLessonPercent;
    private BigDecimal stageRefundRatio;
    private BigDecimal grossRefund;
    private BigDecimal deductionFee;
    private BigDecimal finalRefund;
    private BigDecimal refundableBalance;
    private boolean coolingOffApplied;
}
