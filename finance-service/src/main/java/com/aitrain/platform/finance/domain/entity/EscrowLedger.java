package com.aitrain.platform.finance.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "escrow_ledger", schema = "finance")
public class EscrowLedger extends BaseEntity {
    private Long accountId;
    private String entryType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String refType;
    private Long refId;
    private String remark;
}
