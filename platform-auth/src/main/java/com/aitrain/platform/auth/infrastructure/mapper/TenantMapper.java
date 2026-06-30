package com.aitrain.platform.auth.infrastructure.mapper;

import com.aitrain.platform.auth.domain.entity.Tenant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TenantMapper extends BaseMapper<Tenant> {
}
