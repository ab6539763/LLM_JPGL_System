package com.aitrain.platform.finance.interfaces.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RefundApplyRequest {
    @NotNull
    private Long studentId;
    private Long courseId;
    private BigDecimal applyAmount;
    private String reason;
}
