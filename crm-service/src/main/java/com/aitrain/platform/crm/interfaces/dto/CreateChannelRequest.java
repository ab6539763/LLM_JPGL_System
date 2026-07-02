package com.aitrain.platform.crm.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateChannelRequest {

    @NotBlank(message = "渠道编码不能为空")
    private String channelCode;

    @NotBlank(message = "渠道名称不能为空")
    private String channelName;

    private String costModel;
    private java.math.BigDecimal unitCost;
}
