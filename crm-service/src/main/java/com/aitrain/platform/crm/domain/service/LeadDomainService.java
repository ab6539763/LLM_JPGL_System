package com.aitrain.platform.crm.domain.service;

import cn.hutool.crypto.digest.DigestUtil;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.crm.domain.entity.Lead;
import com.aitrain.platform.crm.domain.enums.LeadStatus;
import com.aitrain.platform.crm.domain.enums.PoolType;
import com.aitrain.platform.crm.infrastructure.mapper.LeadMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 线索领域服务：防撞单、公海私海、状态流转。
 */
@Service
@RequiredArgsConstructor
public class LeadDomainService {

    private final LeadMapper leadMapper;

    public String hashMobile(String mobile) {
        return DigestUtil.sha256Hex(mobile.trim());
    }

    public void checkDuplicate(Long tenantId, String mobileHash, Long excludeLeadId) {
        LambdaQueryWrapper<Lead> wrapper = new LambdaQueryWrapper<Lead>()
                .eq(Lead::getTenantId, tenantId)
                .eq(Lead::getMobileHash, mobileHash)
                .in(Lead::getStatus, LeadStatus.NEW.name(), LeadStatus.ASSIGNED.name(),
                        LeadStatus.FOLLOWING.name())
                .eq(Lead::getDeleted, 0);
        if (excludeLeadId != null) {
            wrapper.ne(Lead::getId, excludeLeadId);
        }
        List<Lead> existing = leadMapper.selectList(wrapper);
        if (!existing.isEmpty()) {
            Lead dup = existing.get(0);
            throw new BusinessException(ErrorCode.LEAD_DUPLICATE.getCode(),
                    "线索已存在，跟进人ID: " + (dup.getOwnerId() != null ? dup.getOwnerId() : "公海"));
        }
    }

    public void assignToPrivate(Lead lead, Long ownerId, int recycleDays) {
        lead.setOwnerId(ownerId);
        lead.setPoolType(PoolType.PRIVATE.name());
        lead.setStatus(LeadStatus.ASSIGNED.name());
        lead.setRecycleAt(LocalDateTime.now().plusDays(recycleDays));
    }

    public void releaseToPublic(Lead lead) {
        lead.setOwnerId(null);
        lead.setPoolType(PoolType.PUBLIC.name());
        lead.setStatus(LeadStatus.NEW.name());
        lead.setRecycleAt(null);
    }

    public void markFollowing(Lead lead) {
        if (LeadStatus.ASSIGNED.name().equals(lead.getStatus()) || LeadStatus.NEW.name().equals(lead.getStatus())) {
            lead.setStatus(LeadStatus.FOLLOWING.name());
        }
        lead.setLastFollowAt(LocalDateTime.now());
    }

    public void markConverted(Lead lead) {
        lead.setStatus(LeadStatus.CONVERTED.name());
        lead.setPoolType(PoolType.PRIVATE.name());
        lead.setRecycleAt(null);
    }
}
