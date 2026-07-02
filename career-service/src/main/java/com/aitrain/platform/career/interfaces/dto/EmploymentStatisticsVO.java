package com.aitrain.platform.career.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class EmploymentStatisticsVO {
    private Long id;
    private String statPeriod;
    private Integer totalGraduated;
    private Integer totalEmployed;
    private BigDecimal employmentRate;
    private String statDefinition;
    private String disclaimer;
    private LocalDateTime generatedAt;
}
