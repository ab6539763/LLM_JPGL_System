package com.aitrain.platform.career.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyEmploymentRequest {
    @NotBlank
    private String verificationMethod;
}
