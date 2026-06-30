package com.aitrain.platform.admin.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "sys_dict", schema = "admin")
public class SysDict extends BaseEntity {
    private String dictCode;
    private String dictName;
    private Integer status;
    private String remark;
}
