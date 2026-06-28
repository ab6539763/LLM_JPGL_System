package com.aitrain.platform.crm.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "channel", schema = "crm")
public class Channel extends BaseEntity {
    private String channelCode;
    private String channelName;
    private String costModel;
    private BigDecimal unitCost;
    private Integer status;
}
