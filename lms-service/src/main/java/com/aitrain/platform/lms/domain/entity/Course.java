package com.aitrain.platform.lms.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "course", schema = "lms")
public class Course extends BaseEntity {
    private String courseCode;
    private String courseName;
    private String courseType;
    private Integer totalLessons;
    private BigDecimal totalHours;
    private BigDecimal price;
    private String category;
    private Integer status;
}
