package com.aitrain.platform.common.datascope;

import lombok.Builder;
import lombok.Data;

import java.util.Collections;
import java.util.Set;

/**
 * 数据权限上下文，由认证模块在登录后填充。
 */
@Data
@Builder
public class DataScopeContext {

    private DataScopeType scopeType;
    private Long campusId;
    private Long deptId;
    @Builder.Default
    private Set<Long> customDeptIds = Collections.emptySet();

    public static DataScopeContext all() {
        return DataScopeContext.builder().scopeType(DataScopeType.ALL).build();
    }
}
