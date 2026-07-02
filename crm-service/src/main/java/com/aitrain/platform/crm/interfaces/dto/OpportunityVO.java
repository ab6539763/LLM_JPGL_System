package com.aitrain.platform.crm.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class OpportunityVO {
    private Long id;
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
