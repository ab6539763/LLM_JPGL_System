package com.aitrain.platform.bi.infrastructure.mapper;

import com.aitrain.platform.bi.domain.entity.MetricSnapshot;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MetricSnapshotMapper extends BaseMapper<MetricSnapshot> {
}
