package com.aitrain.platform.crm.interfaces.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateOpportunityStageRequest {

    @NotNull(message = "商机ID不能为空")
    private Long opportunityId;

    @NotNull(message = "目标阶段不能为空")
    private String stage;
}
