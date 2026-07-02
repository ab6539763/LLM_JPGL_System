package com.aitrain.platform.finance.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class EscrowAccountVO {
    private Long id;
    private Long studentId;
    private Long orderId;
    private BigDecimal totalPrepaid;
    private BigDecimal totalRecognized;
    private BigDecimal totalRefunded;
    private BigDecimal refundableBalance;
    private String accountStatus;
}
