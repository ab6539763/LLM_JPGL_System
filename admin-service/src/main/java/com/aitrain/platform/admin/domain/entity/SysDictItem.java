package com.aitrain.platform.admin.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "sys_dict_item", schema = "admin")
public class SysDictItem extends BaseEntity {
    private Long dictId;
    private String itemValue;
    private String itemLabel;
    private Integer sortOrder;
    private Integer status;
}
