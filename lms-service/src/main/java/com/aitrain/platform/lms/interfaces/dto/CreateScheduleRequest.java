package com.aitrain.platform.lms.interfaces.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateScheduleRequest {

    @NotNull private Long classId;
    @NotNull private Integer lessonIndex;
    private Long teacherId;
    private Long classroomId;
    @NotNull private LocalDateTime startTime;
    @NotNull private LocalDateTime endTime;
    @NotNull private BigDecimal lessonHours;
}
