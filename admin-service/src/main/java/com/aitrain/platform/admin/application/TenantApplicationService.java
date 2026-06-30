package com.aitrain.platform.admin.application;

import com.aitrain.platform.admin.domain.entity.AdminTenant;
import com.aitrain.platform.admin.infrastructure.mapper.AdminTenantMapper;
import com.aitrain.platform.admin.interfaces.dto.TenantVO;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TenantApplicationService {

    private final AdminTenantMapper tenantMapper;

    public TenantVO getCurrent() {
        AdminTenant tenant = tenantMapper.selectById(TenantContext.getTenantId());
        if (tenant == null) {
            throw new BusinessException(ErrorCode.TENANT_NOT_FOUND);
        }
        return toVO(tenant);
    }

    public List<TenantVO> listAll() {
        return tenantMapper.selectList(new LambdaQueryWrapper<AdminTenant>()
                        .eq(AdminTenant::getDeleted, 0)
                        .orderByAsc(AdminTenant::getTenantCode))
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    private TenantVO toVO(AdminTenant tenant) {
        TenantVO vo = new TenantVO();
        BeanUtils.copyProperties(tenant, vo);
        return vo;
    }
}
