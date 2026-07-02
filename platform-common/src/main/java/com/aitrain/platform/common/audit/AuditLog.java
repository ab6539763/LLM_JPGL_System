package com.aitrain.platform.common.audit;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 操作审计日志实体，映射 admin.audit_log 表。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "audit_log", schema = "admin")
public class AuditLog extends BaseEntity {

    private Long operatorId;
    private String operatorName;
    private String module;
    private String action;
    private String targetType;
    private String targetId;
    private String beforeData;
    private String afterData;
    private String ipAddress;
    private String userAgent;
    private String traceId;
}
