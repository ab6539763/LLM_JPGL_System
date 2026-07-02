package com.aitrain.platform.student.interfaces.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EnrollClassRequest {

    @NotNull(message = "学员ID不能为空")
    private Long studentId;

    @NotNull(message = "班级ID不能为空")
    private Long classId;
}
