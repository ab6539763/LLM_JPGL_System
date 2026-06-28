package com.aitrain.platform.common.tenant;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 多租户配置属性。
 */
@Data
@ConfigurationProperties(prefix = "platform.tenant")
public class TenantProperties {

    /** 租户字段名 */
    private String column = "tenant_id";

    /** 忽略多租户过滤的表 */
    private List<String> ignoreTables = new ArrayList<>(List.of(
            "tenant",
            "sys_dict",
            "sys_dict_item",
            "flyway_schema_history"
    ));
}
