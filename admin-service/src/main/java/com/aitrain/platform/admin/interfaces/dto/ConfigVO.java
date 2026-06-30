package com.aitrain.platform.admin.interfaces.dto;

import lombok.Data;

@Data
public class ConfigVO {
    private Long id;
    private String configKey;
    private String configValue;
    private String scope;
}
