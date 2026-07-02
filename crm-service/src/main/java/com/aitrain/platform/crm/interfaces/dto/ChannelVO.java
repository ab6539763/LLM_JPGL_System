package com.aitrain.platform.crm.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChannelVO {
    private Long id;
    private String channelCode;
    private String channelName;
    private String costModel;
    private BigDecimal unitCost;
    private Integer status;
}
