package com.aitrain.platform.bi.infrastructure.mapper;

import com.aitrain.platform.bi.domain.entity.MetricDefinition;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MetricDefinitionMapper extends BaseMapper<MetricDefinition> {
}
