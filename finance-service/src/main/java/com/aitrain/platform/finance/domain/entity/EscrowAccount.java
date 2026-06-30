package com.aitrain.platform.finance.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "escrow_account", schema = "finance")
public class EscrowAccount extends BaseEntity {
    private Long studentId;
    private Long orderId;
    private BigDecimal totalPrepaid;
    private BigDecimal totalRecognized;
    private BigDecimal totalRefunded;
    private BigDecimal refundableBalance;
    private String accountStatus;
    @Version
    private Integer version;
}
