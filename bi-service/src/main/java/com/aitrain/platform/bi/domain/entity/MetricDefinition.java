package com.aitrain.platform.bi.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "metric_definition", schema = "bi")
public class MetricDefinition extends BaseEntity {
    private String metricCode;
    private String metricName;
    private String formula;
    private String dimensions;
    private Integer status;
}
