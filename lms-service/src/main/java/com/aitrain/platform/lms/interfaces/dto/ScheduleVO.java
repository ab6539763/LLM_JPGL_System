package com.aitrain.platform.lms.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ScheduleVO {
    private Long id;
    private Long classId;
    private Integer lessonIndex;
    private Long teacherId;
    private Long classroomId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal lessonHours;
    private String status;
}
