package com.aitrain.platform.lms.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MarkAttendanceRequest {

    @NotNull private Long scheduleId;
    @NotNull private Long studentId;
    @NotBlank private String status;
}
