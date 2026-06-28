package com.aitrain.platform.student.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class StudentVO {
    private Long id;
    private String studentNo;
    private Long leadId;
    private Long customerId;
    private Long orderId;
    private String name;
    private String mobile;
    private Long campusId;
    private Long courseId;
    private String courseName;
    private BigDecimal orderAmount;
    private String enrollmentStatus;
    private LocalDateTime enrolledAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
}
