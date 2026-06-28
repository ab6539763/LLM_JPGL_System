package com.aitrain.platform.lms.interfaces.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class TrainingClassVO {
    private Long id;
    private String classCode;
    private String className;
    private Long courseId;
    private Long teacherId;
    private Long campusId;
    private Integer maxStudents;
    private Integer currentStudents;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
}
