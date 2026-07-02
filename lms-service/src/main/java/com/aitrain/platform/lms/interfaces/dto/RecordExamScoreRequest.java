package com.aitrain.platform.lms.interfaces.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RecordExamScoreRequest {
    @NotNull private Long examId;
    @NotNull private Long studentId;
    @NotNull private BigDecimal score;
}
