package com.aitrain.platform.finance.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "refund_policy", schema = "finance")
public class RefundPolicy extends BaseEntity {
    private String policyName;
    private String policyType;
    private String rulesJson;
    private Long courseId;
    private LocalDate effectiveFrom;
    private Integer status;
}
