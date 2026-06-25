package com.aitrain.platform.auth.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateDeptRequest {

    private Long parentId;
    private Long campusId;

    @NotBlank(message = "部门名称不能为空")
    private String deptName;

    private Integer sortOrder;
    private String leaderName;
}
