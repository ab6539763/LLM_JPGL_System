package com.aitrain.platform.auth.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 权限实体。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "sys_permission", schema = "auth")
public class SysPermission extends BaseEntity {

    private String permCode;
    private String permName;
    private String permType;
    private Long parentId;
    private String path;
    private String icon;
    private Integer sortOrder;
    private Integer status;
}
