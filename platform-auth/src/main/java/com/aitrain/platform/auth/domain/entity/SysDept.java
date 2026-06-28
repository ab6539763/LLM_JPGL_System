package com.aitrain.platform.auth.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 部门实体（树形组织架构）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "sys_dept", schema = "auth")
public class SysDept extends BaseEntity {

    private Long parentId;
    private Long campusId;
    private String deptName;
    private String deptPath;
    private Integer sortOrder;
    private Integer status;
    private String leaderName;
}
