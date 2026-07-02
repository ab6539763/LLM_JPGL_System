package com.aitrain.platform.admin.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateDictItemRequest {
    @NotBlank
    private String itemValue;
    @NotBlank
    private String itemLabel;
    private Integer sortOrder;
}
