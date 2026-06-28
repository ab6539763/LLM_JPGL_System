package com.aitrain.platform.finance.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RefundApproveRequest {
    private BigDecimal approvedAmount;
    private String remark;
}
