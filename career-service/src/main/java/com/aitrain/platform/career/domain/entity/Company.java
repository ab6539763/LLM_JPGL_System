package com.aitrain.platform.career.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "company", schema = "career")
public class Company extends BaseEntity {
    private String companyName;
    private String industry;
    private String contactPerson;
    private String contactPhone;
    private Integer status;
}
