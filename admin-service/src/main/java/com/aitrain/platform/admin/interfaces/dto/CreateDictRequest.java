package com.aitrain.platform.admin.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateDictRequest {
    @NotBlank
    private String dictCode;
    @NotBlank
    private String dictName;
    private String remark;
}
