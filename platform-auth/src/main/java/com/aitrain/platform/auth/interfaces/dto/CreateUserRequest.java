package com.aitrain.platform.auth.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateUserRequest {

    @NotBlank(message = "用户名不能为空")
    @Size(max = 64, message = "用户名最长64字符")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 8, max = 32, message = "密码长度8-32位")
    private String password;

    @NotBlank(message = "姓名不能为空")
    private String realName;

    private String mobile;
    private String email;
    private Long campusId;
    private Long deptId;
}
