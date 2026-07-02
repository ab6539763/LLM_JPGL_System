package com.aitrain.platform.bi.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "metric_snapshot", schema = "bi")
public class MetricSnapshot extends BaseEntity {
    private String metricCode;
    private String dimensionKey;
    private BigDecimal metricValue;
    private LocalDate snapshotDate;
    private String extraJson;
}
