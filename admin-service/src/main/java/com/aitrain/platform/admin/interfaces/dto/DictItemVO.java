package com.aitrain.platform.admin.interfaces.dto;

import lombok.Data;

@Data
public class DictItemVO {
    private Long id;
    private Long dictId;
    private String itemValue;
    private String itemLabel;
    private Integer sortOrder;
    private Integer status;
}
