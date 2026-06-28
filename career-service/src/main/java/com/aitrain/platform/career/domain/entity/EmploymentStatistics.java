package com.aitrain.platform.career.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "employment_statistics", schema = "career")
public class EmploymentStatistics extends BaseEntity {
    private String statPeriod;
    private String statScope;
    private Integer totalGraduated;
    private Integer totalEmployed;
    private BigDecimal employmentRate;
    private String statDefinition;
    private String disclaimer;
    private LocalDateTime generatedAt;
}
