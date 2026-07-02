package com.aitrain.platform.crm.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "channel_cost", schema = "crm")
public class ChannelCost extends BaseEntity {
    private Long channelId;
    private LocalDate costDate;
    private BigDecimal amount;
    private Integer impressionCount;
    private Integer clickCount;
}
