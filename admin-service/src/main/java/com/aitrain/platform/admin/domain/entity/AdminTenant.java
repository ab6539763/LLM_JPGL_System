package com.aitrain.platform.admin.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "tenant", schema = "admin")
public class AdminTenant extends BaseEntity {
    private String tenantCode;
    private String tenantName;
    private String isolationLevel;
    private Integer status;
    private LocalDateTime licenseExpireAt;
    private String configJson;
}
