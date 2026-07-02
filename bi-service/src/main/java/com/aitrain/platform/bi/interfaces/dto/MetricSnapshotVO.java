package com.aitrain.platform.bi.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class MetricSnapshotVO {
    private Long id;
    private String metricCode;
    private String dimensionKey;
    private BigDecimal metricValue;
    private LocalDate snapshotDate;
    private String extraJson;
}
