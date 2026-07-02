package com.aitrain.platform.crm.application;

import com.aitrain.platform.common.audit.Audited;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.crm.domain.entity.Customer;
import com.aitrain.platform.crm.domain.entity.Lead;
import com.aitrain.platform.crm.domain.entity.Opportunity;
import com.aitrain.platform.crm.domain.enums.LeadStatus;
import com.aitrain.platform.crm.domain.enums.OpportunityStage;
import com.aitrain.platform.common.domain.event.integration.LeadConvertedEvent;
import com.aitrain.platform.crm.domain.service.ComplianceCheckService;
import com.aitrain.platform.crm.domain.service.LeadDomainService;
import com.aitrain.platform.crm.infrastructure.mapper.CustomerMapper;
import com.aitrain.platform.crm.infrastructure.mapper.LeadMapper;
import com.aitrain.platform.crm.infrastructure.mapper.OpportunityMapper;
import com.aitrain.platform.crm.interfaces.dto.ConvertLeadRequest;
import com.aitrain.platform.crm.interfaces.dto.OpportunityVO;
import com.aitrain.platform.crm.interfaces.dto.UpdateOpportunityStageRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OpportunityApplicationService {

    private final LeadMapper leadMapper;
    private final CustomerMapper customerMapper;
    private final OpportunityMapper opportunityMapper;
    private final LeadDomainService leadDomainService;
    private final ComplianceCheckService complianceCheckService;
    private final DomainEventPublisher eventPublisher;

    @Transactional
    @Audited(module = "crm", action = "LEAD_CONVERT", targetType = "Opportunity")
    public OpportunityVO convertLead(ConvertLeadRequest request) {
        Lead lead = leadMapper.selectById(request.getLeadId());
        if (lead == null) {
            throw new BusinessException(ErrorCode.LEAD_NOT_FOUND);
        }
        if (LeadStatus.CONVERTED.name().equals(lead.getStatus())) {
            throw new BusinessException(ErrorCode.LEAD_STATUS_INVALID.getCode(), "线索已转化");
        }

        Customer customer = new Customer();
        customer.setTenantId(TenantContext.getTenantId());
        customer.setLeadId(lead.getId());
        customer.setName(lead.getName());
        customer.setMobile(lead.getMobile());
        customerMapper.insert(customer);

        Opportunity opportunity = new Opportunity();
        opportunity.setTenantId(TenantContext.getTenantId());
        opportunity.setCustomerId(customer.getId());
        opportunity.setLeadId(lead.getId());
        opportunity.setStage(OpportunityStage.S1.name());
        opportunity.setExpectedAmount(request.getExpectedAmount());
        opportunity.setCourseId(request.getCourseId() != null ? request.getCourseId() : lead.getIntendedCourseId());
        opportunity.setCourseName(request.getCourseName());
        opportunity.setOwnerId(lead.getOwnerId() != null ? lead.getOwnerId() : TenantContext.getUserId());
        opportunity.setWinProbability(complianceCheckService.getStageWinProbability(OpportunityStage.S1));
        opportunity.setStatus("OPEN");
        opportunityMapper.insert(opportunity);

        leadDomainService.markConverted(lead);
        leadMapper.updateById(lead);

        LeadConvertedEvent event = new LeadConvertedEvent();
        event.setLeadId(lead.getId());
        event.setCustomerId(customer.getId());
        event.setOpportunityId(opportunity.getId());
        eventPublisher.publish(event);

        return toVO(opportunity);
    }

    public PageResult<OpportunityVO> listOpportunities(long pageNum, long pageSize, String stage) {
        LambdaQueryWrapper<Opportunity> wrapper = new LambdaQueryWrapper<Opportunity>()
                .eq(Opportunity::getTenantId, TenantContext.getTenantId())
                .eq(Opportunity::getDeleted, 0)
                .orderByDesc(Opportunity::getCreatedAt);
        if (stage != null && !stage.isBlank()) {
            wrapper.eq(Opportunity::getStage, stage);
        }
        Page<Opportunity> page = opportunityMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        List<OpportunityVO> list = page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(list, page.getTotal(), pageNum, pageSize);
    }

    @Transactional
    @Audited(module = "crm", action = "OPPORTUNITY_STAGE_UPDATE", targetType = "Opportunity")
    public OpportunityVO updateStage(UpdateOpportunityStageRequest request) {
        Opportunity opportunity = opportunityMapper.selectById(request.getOpportunityId());
        if (opportunity == null) {
            throw new BusinessException(ErrorCode.OPPORTUNITY_NOT_FOUND);
        }
        OpportunityStage stage = OpportunityStage.valueOf(request.getStage());
        opportunity.setStage(stage.name());
        opportunity.setWinProbability(complianceCheckService.getStageWinProbability(stage));
        opportunityMapper.updateById(opportunity);
        return toVO(opportunity);
    }

    private OpportunityVO toVO(Opportunity opportunity) {
        OpportunityVO vo = new OpportunityVO();
        BeanUtils.copyProperties(opportunity, vo);
        return vo;
    }
}
