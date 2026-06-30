package com.aitrain.platform.finance.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RevenueRecordVO {
    private Long id;
    private Long consumptionId;
    private Long studentId;
    private BigDecimal recognizedAmount;
    private LocalDateTime recognizedAt;
    private String accountingPeriod;
    private String idempotentKey;
}
