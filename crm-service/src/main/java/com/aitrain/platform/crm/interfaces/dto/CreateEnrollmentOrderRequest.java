package com.aitrain.platform.crm.interfaces.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateEnrollmentOrderRequest {

    @NotNull(message = "商机ID不能为空")
    private Long opportunityId;

    @NotNull(message = "原价不能为空")
    private BigDecimal originalPrice;

    private BigDecimal discountAmount;
    private String courseName;
}
