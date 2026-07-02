package com.aitrain.platform.admin.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AuditLogVO {
    private Long id;
    private Long operatorId;
    private String operatorName;
    private String module;
    private String action;
    private String targetType;
    private String targetId;
    private String traceId;
    private LocalDateTime createdAt;
}
