package com.aitrain.platform.lms.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateAssignmentRequest {
    @NotNull private Long classId;
    @NotBlank private String title;
    private String description;
    private LocalDateTime dueAt;
}
