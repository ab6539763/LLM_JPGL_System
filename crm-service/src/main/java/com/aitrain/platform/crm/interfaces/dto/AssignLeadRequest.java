package com.aitrain.platform.crm.interfaces.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignLeadRequest {

    @NotNull(message = "线索ID不能为空")
    private Long leadId;

    /** 目标跟进人，null 表示领取到当前用户 */
    private Long ownerId;
}
