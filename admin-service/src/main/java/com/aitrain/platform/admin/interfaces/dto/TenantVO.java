package com.aitrain.platform.admin.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TenantVO {
    private Long id;
    private String tenantCode;
    private String tenantName;
    private String isolationLevel;
    private Integer status;
    private LocalDateTime licenseExpireAt;
}
