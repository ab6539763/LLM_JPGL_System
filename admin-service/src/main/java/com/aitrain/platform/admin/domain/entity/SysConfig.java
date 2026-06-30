package com.aitrain.platform.admin.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "sys_config", schema = "admin")
public class SysConfig extends BaseEntity {
    private String configKey;
    private String configValue;
    private String scope;
}
