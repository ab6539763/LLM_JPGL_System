package com.aitrain.platform.lms.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "attendance", schema = "lms")
public class Attendance extends BaseEntity {
    private Long scheduleId;
    private Long studentId;
    private String status;
    private LocalDateTime checkInAt;
}
