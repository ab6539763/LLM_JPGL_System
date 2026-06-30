package com.aitrain.platform.admin.application;

import com.aitrain.platform.admin.domain.entity.SysConfig;
import com.aitrain.platform.admin.infrastructure.mapper.SysConfigMapper;
import com.aitrain.platform.admin.interfaces.dto.ConfigVO;
import com.aitrain.platform.admin.interfaces.dto.UpdateConfigRequest;
import com.aitrain.platform.common.audit.Audited;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConfigApplicationService {

    private final SysConfigMapper configMapper;

    public List<ConfigVO> listConfigs() {
        Long tenantId = TenantContext.getTenantId();
        return configMapper.selectList(new LambdaQueryWrapper<SysConfig>()
                        .and(w -> w.eq(SysConfig::getTenantId, tenantId).or().eq(SysConfig::getScope, "GLOBAL"))
                        .eq(SysConfig::getDeleted, 0)
                        .orderByAsc(SysConfig::getConfigKey))
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    public ConfigVO getByKey(String key) {
        SysConfig config = configMapper.selectOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getTenantId, TenantContext.getTenantId())
                .eq(SysConfig::getConfigKey, key)
                .eq(SysConfig::getDeleted, 0)
                .last("LIMIT 1"));
        if (config == null) {
            throw new BusinessException(ErrorCode.CONFIG_NOT_FOUND);
        }
        return toVO(config);
    }

    @Transactional
    @Audited(module = "admin", action = "CONFIG_UPDATE", targetType = "SysConfig")
    public ConfigVO update(String key, UpdateConfigRequest request) {
        SysConfig config = configMapper.selectOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getTenantId, TenantContext.getTenantId())
                .eq(SysConfig::getConfigKey, key)
                .eq(SysConfig::getDeleted, 0)
                .last("LIMIT 1"));
        if (config == null) {
            config = new SysConfig();
            config.setTenantId(TenantContext.getTenantId());
            config.setConfigKey(key);
            config.setScope("TENANT");
            config.setConfigValue(request.getConfigValue());
            configMapper.insert(config);
        } else {
            config.setConfigValue(request.getConfigValue());
            configMapper.updateById(config);
        }
        return toVO(config);
    }

    private ConfigVO toVO(SysConfig config) {
        ConfigVO vo = new ConfigVO();
        BeanUtils.copyProperties(config, vo);
        return vo;
    }
}
