package com.aitrain.platform.bi.interfaces.dto;

import lombok.Data;

@Data
public class MetricDefinitionVO {
    private Long id;
    private String metricCode;
    private String metricName;
    private String formula;
    private String dimensions;
}
