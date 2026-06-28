package com.aitrain.platform.lms.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "schedule", schema = "lms")
public class Schedule extends BaseEntity {
    private Long classId;
    private Integer lessonIndex;
    private Long teacherId;
    private Long classroomId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private java.math.BigDecimal lessonHours;
    private String status;
}
