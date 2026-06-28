package com.aitrain.platform.crm.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class EnrollmentOrderVO {
    private Long id;
    private String orderNo;
    private Long opportunityId;
    private Long customerId;
    private Long leadId;
    private Long courseId;
    private String courseName;
    private BigDecimal originalPrice;
    private BigDecimal discountAmount;
    private BigDecimal payableAmount;
    private String status;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
}
