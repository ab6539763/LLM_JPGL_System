package com.aitrain.platform.auth.interfaces.dto;

import lombok.Data;

@Data
public class CampusVO {

    private Long id;
    private String campusCode;
    private String campusName;
    private String address;
    private Integer status;
}
