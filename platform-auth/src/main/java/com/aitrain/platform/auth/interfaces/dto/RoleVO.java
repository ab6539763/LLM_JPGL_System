package com.aitrain.platform.auth.interfaces.dto;

import lombok.Data;

@Data
public class RoleVO {

    private Long id;
    private String roleCode;
    private String roleName;
    private String dataScope;
    private Integer status;
    private String remark;
}
