package com.aitrain.platform.admin.interfaces.dto;

import lombok.Data;

@Data
public class DictVO {
    private Long id;
    private String dictCode;
    private String dictName;
    private Integer status;
    private String remark;
}
