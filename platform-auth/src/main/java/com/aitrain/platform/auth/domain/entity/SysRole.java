package com.aitrain.platform.auth.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色实体。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "sys_role", schema = "auth")
public class SysRole extends BaseEntity {

    private String roleCode;
    private String roleName;
    private String dataScope;
    private Integer sortOrder;
    private Integer status;
    private String remark;
}
