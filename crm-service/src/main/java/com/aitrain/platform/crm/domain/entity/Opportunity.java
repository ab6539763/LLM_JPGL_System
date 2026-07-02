package com.aitrain.platform.crm.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "opportunity", schema = "crm")
public class Opportunity extends BaseEntity {
    private Long customerId;
    private Long leadId;
    private String stage;
    private BigDecimal expectedAmount;
    private Long courseId;
    private String courseName;
    private Long ownerId;
    private Integer winProbability;
    private LocalDate expectedCloseDate;
    private String status;
}
