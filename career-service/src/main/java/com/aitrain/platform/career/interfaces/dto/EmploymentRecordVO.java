package com.aitrain.platform.career.interfaces.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class EmploymentRecordVO {
    private Long id;
    private Long studentId;
    private String companyName;
    private String position;
    private String employmentType;
    private LocalDate employedAt;
    private Boolean verified;
    private String verificationMethod;
}
