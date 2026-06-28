package com.aitrain.platform.finance.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "revenue_record", schema = "finance")
public class RevenueRecord extends BaseEntity {
    private Long consumptionId;
    private Long studentId;
    private BigDecimal recognizedAmount;
    private LocalDateTime recognizedAt;
    private String accountingPeriod;
    private String idempotentKey;
}
