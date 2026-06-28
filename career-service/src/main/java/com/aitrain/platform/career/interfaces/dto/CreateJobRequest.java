package com.aitrain.platform.career.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateJobRequest {
    @NotNull
    private Long companyId;
    @NotBlank
    private String jobTitle;
    private String jobDescription;
    private String location;
    private String employmentType;
}
