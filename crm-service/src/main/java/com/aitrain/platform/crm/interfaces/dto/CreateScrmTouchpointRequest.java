package com.aitrain.platform.crm.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateScrmTouchpointRequest {

    private Long leadId;
    private Long customerId;

    @NotBlank(message = "触点类型不能为空")
    private String touchType;

    private String content;
    private String externalUserId;
}
