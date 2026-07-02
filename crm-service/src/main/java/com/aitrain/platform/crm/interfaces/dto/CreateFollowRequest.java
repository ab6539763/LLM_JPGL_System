package com.aitrain.platform.crm.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateFollowRequest {

    @NotNull(message = "线索ID不能为空")
    private Long leadId;

    @NotBlank(message = "跟进类型不能为空")
    private String followType;

    @NotBlank(message = "跟进内容不能为空")
    private String content;

    private String nextAction;
    private LocalDateTime nextFollowAt;
}
