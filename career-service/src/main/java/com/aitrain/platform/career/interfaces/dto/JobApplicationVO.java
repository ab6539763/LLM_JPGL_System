package com.aitrain.platform.career.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JobApplicationVO {
    private Long id;
    private Long studentId;
    private Long jobId;
    private String status;
    private LocalDateTime appliedAt;
    private String remark;
}
