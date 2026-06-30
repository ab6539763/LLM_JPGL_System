package com.aitrain.platform.admin.interfaces.dto;

import lombok.Data;

@Data
public class ComplianceRuleVO {
    private Long id;
    private String ruleType;
    private String ruleContent;
    private Boolean enabled;
}
