package com.aitrain.platform.lms.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "training_class", schema = "lms")
public class TrainingClass extends BaseEntity {
    private String classCode;
    private String className;
    private Long courseId;
    private Long teacherId;
    private Long campusId;
    private Integer maxStudents;
    private Integer currentStudents;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
}
