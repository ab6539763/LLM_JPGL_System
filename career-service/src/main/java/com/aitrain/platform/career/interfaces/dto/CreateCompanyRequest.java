package com.aitrain.platform.career.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateCompanyRequest {
    @NotBlank
    private String companyName;
    private String industry;
    private String contactPerson;
    private String contactPhone;
}
