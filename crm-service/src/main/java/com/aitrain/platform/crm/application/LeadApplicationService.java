package com.aitrain.platform.crm.application;

import cn.hutool.core.util.IdUtil;
import com.aitrain.platform.common.audit.Audited;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.crm.domain.entity.Channel;
import com.aitrain.platform.crm.domain.entity.Lead;
import com.aitrain.platform.crm.domain.enums.LeadStatus;
import com.aitrain.platform.crm.domain.enums.PoolType;
import com.aitrain.platform.common.domain.event.integration.LeadAssignedEvent;
import com.aitrain.platform.common.domain.event.integration.LeadCreatedEvent;
import com.aitrain.platform.crm.domain.service.LeadDomainService;
import com.aitrain.platform.crm.infrastructure.mapper.ChannelMapper;
import com.aitrain.platform.crm.infrastructure.mapper.LeadMapper;
import com.aitrain.platform.crm.interfaces.dto.AssignLeadRequest;
import com.aitrain.platform.crm.interfaces.dto.CreateLeadRequest;
import com.aitrain.platform.crm.interfaces.dto.LeadVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeadApplicationService {

    private final LeadMapper leadMapper;
    private final ChannelMapper channelMapper;
    private final LeadDomainService leadDomainService;
    private final DomainEventPublisher eventPublisher;
    private final JdbcTemplate jdbcTemplate;

    public PageResult<LeadVO> listLeads(long pageNum, long pageSize, String poolType, String status, String keyword) {
        LambdaQueryWrapper<Lead> wrapper = new LambdaQueryWrapper<Lead>()
                .eq(Lead::getTenantId, TenantContext.getTenantId())
                .eq(Lead::getDeleted, 0)
                .orderByDesc(Lead::getCreatedAt);
        if (poolType != null && !poolType.isBlank()) {
            wrapper.eq(Lead::getPoolType, poolType);
        }
        if (status != null && !status.isBlank()) {
            wrapper.eq(Lead::getStatus, status);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Lead::getName, keyword).or().like(Lead::getMobile, keyword));
        }
        Page<Lead> page = leadMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        Map<Long, String> channelNames = loadChannelNames(page.getRecords());
        List<LeadVO> list = page.getRecords().stream()
                .map(l -> toVO(l, channelNames.get(l.getChannelId())))
                .collect(Collectors.toList());
        return PageResult.of(list, page.getTotal(), pageNum, pageSize);
    }

    public LeadVO getLead(Long id) {
        Lead lead = getLeadOrThrow(id);
        String channelName = lead.getChannelId() != null
                ? channelMapper.selectById(lead.getChannelId()) != null
                ? channelMapper.selectById(lead.getChannelId()).getChannelName() : null
                : null;
        return toVO(lead, channelName);
    }

    @Transactional
    @Audited(module = "crm", action = "LEAD_CREATE", targetType = "Lead")
    public LeadVO createLead(CreateLeadRequest request) {
        Long tenantId = TenantContext.getTenantId();
        String mobileHash = leadDomainService.hashMobile(request.getMobile());
        leadDomainService.checkDuplicate(tenantId, mobileHash, null);

        if (request.getChannelId() != null && channelMapper.selectById(request.getChannelId()) == null) {
            throw new BusinessException(ErrorCode.CHANNEL_NOT_FOUND);
        }

        Lead lead = new Lead();
        lead.setTenantId(tenantId);
        lead.setLeadNo(generateLeadNo());
        lead.setName(request.getName());
        lead.setMobile(request.getMobile());
        lead.setMobileHash(mobileHash);
        lead.setChannelId(request.getChannelId());
        lead.setIntendedCourseId(request.getIntendedCourseId());
        lead.setUtmSource(request.getUtmSource());
        lead.setUtmCampaign(request.getUtmCampaign());
        lead.setStatus(LeadStatus.NEW.name());
        lead.setPoolType(PoolType.PUBLIC.name());

        if (Boolean.TRUE.equals(request.getAssignToMe())) {
            leadDomainService.assignToPrivate(lead, TenantContext.getUserId(), getRecycleDays());
        }

        leadMapper.insert(lead);

        LeadCreatedEvent event = new LeadCreatedEvent();
        event.setLeadId(lead.getId());
        event.setLeadNo(lead.getLeadNo());
        event.setName(lead.getName());
        event.setChannelId(lead.getChannelId());
        eventPublisher.publish(event);

        return getLead(lead.getId());
    }

    @Transactional
    @Audited(module = "crm", action = "LEAD_ASSIGN", targetType = "Lead")
    public LeadVO assignLead(AssignLeadRequest request) {
        Lead lead = getLeadOrThrow(request.getLeadId());
        if (LeadStatus.CONVERTED.name().equals(lead.getStatus())) {
            throw new BusinessException(ErrorCode.LEAD_STATUS_INVALID);
        }
        Long ownerId = request.getOwnerId() != null ? request.getOwnerId() : TenantContext.getUserId();
        leadDomainService.assignToPrivate(lead, ownerId, getRecycleDays());
        leadMapper.updateById(lead);

        LeadAssignedEvent event = new LeadAssignedEvent();
        event.setLeadId(lead.getId());
        event.setOwnerId(ownerId);
        event.setPoolType(lead.getPoolType());
        eventPublisher.publish(event);

        return getLead(lead.getId());
    }

    @Transactional
    public LeadVO claimFromPublicPool(Long leadId) {
        Lead lead = getLeadOrThrow(leadId);
        if (!PoolType.PUBLIC.name().equals(lead.getPoolType())) {
            throw new BusinessException(ErrorCode.LEAD_STATUS_INVALID.getCode(), "仅可领取公海线索");
        }
        AssignLeadRequest req = new AssignLeadRequest();
        req.setLeadId(leadId);
        req.setOwnerId(TenantContext.getUserId());
        return assignLead(req);
    }

    @Transactional
    public int recycleOverdueLeads() {
        List<Lead> overdue = leadMapper.selectList(new LambdaQueryWrapper<Lead>()
                .eq(Lead::getTenantId, TenantContext.getTenantId())
                .eq(Lead::getPoolType, PoolType.PRIVATE.name())
                .in(Lead::getStatus, LeadStatus.ASSIGNED.name(), LeadStatus.FOLLOWING.name())
                .lt(Lead::getRecycleAt, LocalDateTime.now())
                .eq(Lead::getDeleted, 0));
        for (Lead lead : overdue) {
            leadDomainService.releaseToPublic(lead);
            leadMapper.updateById(lead);
        }
        return overdue.size();
    }

    private Lead getLeadOrThrow(Long id) {
        Lead lead = leadMapper.selectById(id);
        if (lead == null) {
            throw new BusinessException(ErrorCode.LEAD_NOT_FOUND);
        }
        return lead;
    }

    private String generateLeadNo() {
        return "LD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + IdUtil.fastSimpleUUID().substring(0, 4).toUpperCase();
    }

    private int getRecycleDays() {
        try {
            Integer days = jdbcTemplate.queryForObject("""
                    SELECT CAST(config_value AS INT) FROM admin.sys_config
                    WHERE tenant_id = ? AND config_key = 'lead.recycle.days' AND deleted = 0
                    """, Integer.class, TenantContext.getTenantId());
            return days != null ? days : 7;
        } catch (Exception e) {
            return 7;
        }
    }

    private Map<Long, String> loadChannelNames(List<Lead> leads) {
        List<Long> ids = leads.stream().map(Lead::getChannelId).filter(id -> id != null).distinct().toList();
        if (ids.isEmpty()) {
            return Map.of();
        }
        return channelMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Channel::getId, Channel::getChannelName));
    }

    private LeadVO toVO(Lead lead, String channelName) {
        LeadVO vo = new LeadVO();
        BeanUtils.copyProperties(lead, vo);
        vo.setChannelName(channelName);
        return vo;
    }
}
