package com.aitrain.platform.career.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "employment_record", schema = "career")
public class EmploymentRecord extends BaseEntity {
    private Long studentId;
    private String companyName;
    private String position;
    private String employmentType;
    private LocalDate employedAt;
    private Boolean verified;
    private String verificationMethod;
}
