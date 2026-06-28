package com.aitrain.platform.career.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GenerateStatisticsRequest {
    @NotBlank
    private String statPeriod;
}
