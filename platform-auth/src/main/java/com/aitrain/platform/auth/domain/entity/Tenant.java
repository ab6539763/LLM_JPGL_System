package com.aitrain.platform.auth.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 租户实体。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "tenant", schema = "admin")
public class Tenant extends BaseEntity {

    private String tenantCode;
    private String tenantName;
    private String isolationLevel;
    private Integer status;
    private LocalDateTime licenseExpireAt;
    private String configJson;
}
