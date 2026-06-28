package com.aitrain.platform.career.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateEmploymentRecordRequest {
    @NotNull
    private Long studentId;
    @NotBlank
    private String companyName;
    @NotBlank
    private String position;
    private String employmentType;
    @NotNull
    private LocalDate employedAt;
}
