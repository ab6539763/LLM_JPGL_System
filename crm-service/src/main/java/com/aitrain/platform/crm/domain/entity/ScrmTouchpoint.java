package com.aitrain.platform.crm.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "scrm_touchpoint", schema = "crm")
public class ScrmTouchpoint extends BaseEntity {
    private Long leadId;
    private Long customerId;
    private String touchType;
    private String content;
    private String externalUserId;
    private Long operatorId;
}
