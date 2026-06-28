package com.aitrain.platform.student.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "class_enrollment", schema = "student")
public class ClassEnrollment extends BaseEntity {
    private Long studentId;
    private Long classId;
    private String enrollStatus;
    private LocalDateTime joinedAt;
}
