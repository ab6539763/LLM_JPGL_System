package com.aitrain.platform.crm.application;

import com.aitrain.platform.common.audit.Audited;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.crm.domain.entity.FollowRecord;
import com.aitrain.platform.crm.domain.entity.Lead;
import com.aitrain.platform.crm.domain.enums.LeadStatus;
import com.aitrain.platform.crm.domain.service.ComplianceCheckService;
import com.aitrain.platform.crm.domain.service.LeadDomainService;
import com.aitrain.platform.crm.infrastructure.mapper.FollowRecordMapper;
import com.aitrain.platform.crm.infrastructure.mapper.LeadMapper;
import com.aitrain.platform.crm.interfaces.dto.CreateFollowRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FollowApplicationService {

    private final FollowRecordMapper followRecordMapper;
    private final LeadMapper leadMapper;
    private final LeadDomainService leadDomainService;
    private final ComplianceCheckService complianceCheckService;

    @Transactional
    @Audited(module = "crm", action = "LEAD_FOLLOW", targetType = "FollowRecord")
    public void addFollowRecord(CreateFollowRequest request) {
        complianceCheckService.checkContent("FOLLOW_NOTE", request.getContent());

        Lead lead = leadMapper.selectById(request.getLeadId());
        if (lead == null) {
            throw new BusinessException(ErrorCode.LEAD_NOT_FOUND);
        }
        if (LeadStatus.CONVERTED.name().equals(lead.getStatus()) || LeadStatus.INVALID.name().equals(lead.getStatus())) {
            throw new BusinessException(ErrorCode.LEAD_STATUS_INVALID);
        }

        FollowRecord record = new FollowRecord();
        record.setTenantId(TenantContext.getTenantId());
        record.setLeadId(request.getLeadId());
        record.setFollowType(request.getFollowType());
        record.setContent(request.getContent());
        record.setNextAction(request.getNextAction());
        record.setFollowerId(TenantContext.getUserId());
        record.setNextFollowAt(request.getNextFollowAt());
        followRecordMapper.insert(record);

        leadDomainService.markFollowing(lead);
        lead.setNextFollowAt(request.getNextFollowAt());
        leadMapper.updateById(lead);
    }
}
