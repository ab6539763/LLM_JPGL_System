package com.aitrain.platform.crm.interfaces.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ConvertLeadRequest {

    @NotNull(message = "线索ID不能为空")
    private Long leadId;

    private Long courseId;
    private String courseName;
    private BigDecimal expectedAmount;
}
