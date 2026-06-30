package com.aitrain.platform.finance.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class EscrowLedgerVO {
    private Long id;
    private String entryType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String refType;
    private Long refId;
    private String remark;
    private LocalDateTime createdAt;
}
