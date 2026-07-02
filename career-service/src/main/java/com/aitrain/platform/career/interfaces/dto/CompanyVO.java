package com.aitrain.platform.career.interfaces.dto;

import lombok.Data;

@Data
public class CompanyVO {
    private Long id;
    private String companyName;
    private String industry;
    private String contactPerson;
    private String contactPhone;
}
