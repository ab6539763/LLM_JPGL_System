package com.aitrain.platform.student.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "student", schema = "student")
public class Student extends BaseEntity {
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
}
