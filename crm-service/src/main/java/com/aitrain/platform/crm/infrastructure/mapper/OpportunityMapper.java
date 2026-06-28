package com.aitrain.platform.crm.infrastructure.mapper;

import com.aitrain.platform.crm.domain.entity.Opportunity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OpportunityMapper extends BaseMapper<Opportunity> {
}
