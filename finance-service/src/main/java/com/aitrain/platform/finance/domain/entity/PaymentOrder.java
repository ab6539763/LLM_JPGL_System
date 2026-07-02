package com.aitrain.platform.finance.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "payment_order", schema = "finance")
public class PaymentOrder extends BaseEntity {
    private String paymentNo;
    private Long enrollmentOrderId;
    private Long studentId;
    private BigDecimal amount;
    private String payMethod;
    private String payStatus;
    private LocalDateTime paidAt;
    private String transactionRef;
}
