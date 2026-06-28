package com.aitrain.platform.crm.application;

import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.crm.infrastructure.mapper.LeadMapper;
import com.aitrain.platform.crm.domain.entity.Lead;
import com.aitrain.platform.crm.domain.enums.PoolType;
import com.aitrain.platform.crm.domain.service.LeadDomainService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 线索 SLA 定时任务：超时未跟进回收公海。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LeadRecycleScheduler {

    private final LeadMapper leadMapper;
    private final LeadDomainService leadDomainService;
    private final JdbcTemplate jdbcTemplate;

    @Scheduled(cron = "0 0 2 * * ?")
    public void recycleOverdueLeads() {
        List<Long> tenantIds = jdbcTemplate.queryForList(
                "SELECT id FROM admin.tenant WHERE status = 1 AND deleted = 0", Long.class);
        for (Long tenantId : tenantIds) {
            TenantContext.setTenantId(tenantId);
            try {
                List<Lead> overdue = leadMapper.selectList(new LambdaQueryWrapper<Lead>()
                        .eq(Lead::getTenantId, tenantId)
                        .eq(Lead::getPoolType, PoolType.PRIVATE.name())
                        .lt(Lead::getRecycleAt, LocalDateTime.now())
                        .eq(Lead::getDeleted, 0));
                for (Lead lead : overdue) {
                    leadDomainService.releaseToPublic(lead);
                    leadMapper.updateById(lead);
                }
                if (!overdue.isEmpty()) {
                    log.info("租户 {} 回收公海线索 {} 条", tenantId, overdue.size());
                }
            } finally {
                TenantContext.clear();
            }
        }
    }
}
