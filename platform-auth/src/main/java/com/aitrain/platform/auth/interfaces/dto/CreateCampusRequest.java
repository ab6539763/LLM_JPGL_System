package com.aitrain.platform.auth.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateCampusRequest {

    @NotBlank(message = "校区编码不能为空")
    private String campusCode;

    @NotBlank(message = "校区名称不能为空")
    private String campusName;

    private String address;
}
