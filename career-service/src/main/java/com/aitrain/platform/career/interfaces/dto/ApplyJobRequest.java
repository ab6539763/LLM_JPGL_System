package com.aitrain.platform.career.interfaces.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApplyJobRequest {
    @NotNull
    private Long studentId;
    @NotNull
    private Long jobId;
    private String remark;
}
