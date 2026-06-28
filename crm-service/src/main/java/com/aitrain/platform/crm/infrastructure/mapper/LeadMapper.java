package com.aitrain.platform.crm.infrastructure.mapper;

import com.aitrain.platform.crm.domain.entity.Lead;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LeadMapper extends BaseMapper<Lead> {
}
