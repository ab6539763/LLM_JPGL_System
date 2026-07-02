package com.aitrain.platform.crm.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "enrollment_order", schema = "crm")
public class EnrollmentOrder extends BaseEntity {
    private String orderNo;
    private Long opportunityId;
    private Long customerId;
    private Long leadId;
    private Long courseId;
    private String courseName;
    private BigDecimal originalPrice;
    private BigDecimal discountAmount;
    private BigDecimal payableAmount;
    private String discountApprovalId;
    private Long contractId;
    private String status;
    private LocalDateTime paidAt;
}
