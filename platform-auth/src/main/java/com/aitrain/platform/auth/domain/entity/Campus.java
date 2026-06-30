package com.aitrain.platform.auth.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 校区实体。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "campus", schema = "admin")
public class Campus extends BaseEntity {

    private String campusCode;
    private String campusName;
    private String address;
    private Integer status;
}
