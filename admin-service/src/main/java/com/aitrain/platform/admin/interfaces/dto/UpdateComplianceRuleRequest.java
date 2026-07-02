package com.aitrain.platform.admin.interfaces.dto;

import lombok.Data;

@Data
public class UpdateComplianceRuleRequest {
    private String ruleContent;
    private Boolean enabled;
}
