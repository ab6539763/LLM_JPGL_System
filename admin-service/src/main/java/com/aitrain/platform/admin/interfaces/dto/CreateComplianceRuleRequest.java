package com.aitrain.platform.admin.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateComplianceRuleRequest {
    @NotBlank
    private String ruleType;
    @NotBlank
    private String ruleContent;
}
