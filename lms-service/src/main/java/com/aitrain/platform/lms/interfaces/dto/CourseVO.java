package com.aitrain.platform.lms.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CourseVO {
    private Long id;
    private String courseCode;
    private String courseName;
    private String courseType;
    private Integer totalLessons;
    private BigDecimal totalHours;
    private BigDecimal price;
    private String category;
}
