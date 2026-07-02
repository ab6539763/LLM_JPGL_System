package com.aitrain.platform.lms.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateExamRequest {
    @NotNull private Long classId;
    @NotBlank private String examName;
    @NotNull private BigDecimal totalScore;
    @NotNull private BigDecimal passScore;
    private LocalDateTime examAt;
}
