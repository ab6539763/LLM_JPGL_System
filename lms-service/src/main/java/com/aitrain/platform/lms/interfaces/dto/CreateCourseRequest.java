package com.aitrain.platform.lms.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateCourseRequest {

    @NotBlank(message = "课程编码不能为空")
    private String courseCode;

    @NotBlank(message = "课程名称不能为空")
    private String courseName;

    private String courseType;
    @NotNull(message = "总课时不能为空")
    private Integer totalLessons;
    private BigDecimal totalHours;
    private BigDecimal price;
    private String category;
}
