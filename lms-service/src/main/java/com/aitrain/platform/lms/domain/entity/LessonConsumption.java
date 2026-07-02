package com.aitrain.platform.lms.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "lesson_consumption", schema = "lms")
public class LessonConsumption extends BaseEntity {
    private Long studentId;
    private Long scheduleId;
    private Long classId;
    private Integer lessonIndex;
    private BigDecimal consumedHours;
    private BigDecimal consumedAmount;
    private Boolean financeSynced;
    private String idempotentKey;
}
