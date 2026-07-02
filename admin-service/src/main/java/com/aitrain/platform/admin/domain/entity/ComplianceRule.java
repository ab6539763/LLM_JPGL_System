package com.aitrain.platform.admin.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "compliance_rule", schema = "admin")
public class ComplianceRule extends BaseEntity {
    private String ruleType;
    private String ruleContent;
    private Boolean enabled;
}
