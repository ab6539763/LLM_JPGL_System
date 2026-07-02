package com.aitrain.platform.finance.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RefundRequestVO {
    private Long id;
    private String refundNo;
    private Long studentId;
    private Long orderId;
    private BigDecimal applyAmount;
    private BigDecimal calculatedAmount;
    private BigDecimal approvedAmount;
    private String status;
    private LocalDateTime appliedAt;
    private LocalDateTime approvedAt;
}
