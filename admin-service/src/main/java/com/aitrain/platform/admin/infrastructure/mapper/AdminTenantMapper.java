package com.aitrain.platform.admin.infrastructure.mapper;

import com.aitrain.platform.admin.domain.entity.AdminTenant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AdminTenantMapper extends BaseMapper<AdminTenant> {
}
