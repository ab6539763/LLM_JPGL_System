package com.aitrain.platform.finance.interfaces.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefundCalculateRequest {
    @NotNull
    private Long studentId;
    private Long courseId;
}
