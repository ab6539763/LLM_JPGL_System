package com.aitrain.platform.finance.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "refund_request", schema = "finance")
public class RefundRequest extends BaseEntity {
    private String refundNo;
    private Long studentId;
    private Long orderId;
    private BigDecimal applyAmount;
    private BigDecimal calculatedAmount;
    private BigDecimal approvedAmount;
    private String calculationDetail;
    private String status;
    private String workflowInstanceId;
    private LocalDateTime appliedAt;
    private LocalDateTime approvedAt;
}
