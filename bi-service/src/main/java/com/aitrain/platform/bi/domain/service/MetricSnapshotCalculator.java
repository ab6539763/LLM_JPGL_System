package com.aitrain.platform.bi.domain.service;

import com.aitrain.platform.bi.domain.entity.MetricSnapshot;
import com.aitrain.platform.bi.infrastructure.mapper.EventFactMapper;
import com.aitrain.platform.bi.infrastructure.mapper.MetricSnapshotMapper;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MetricSnapshotCalculator {

    private final JdbcTemplate jdbcTemplate;
    private final EventFactMapper eventFactMapper;
    private final MetricSnapshotMapper metricSnapshotMapper;
    private final ObjectMapper objectMapper;

    public List<MetricSnapshot> generate(LocalDate snapshotDate) {
        Long tenantId = TenantContext.getTenantId();
        List<MetricSnapshot> results = new ArrayList<>();

        results.add(upsert(tenantId, "CAC", "tenant:all", snapshotDate,
                calculateCac(tenantId), null));
        results.add(upsert(tenantId, "LEAD_CONVERSION_RATE", "tenant:all", snapshotDate,
                calculateLeadConversionRate(tenantId), null));
        results.add(upsert(tenantId, "COMPLETION_RATE", "tenant:all", snapshotDate,
                calculateCompletionRate(tenantId), null));
        results.add(upsert(tenantId, "REFUND_RATE", "tenant:all", snapshotDate,
                calculateRefundRate(tenantId), null));
        results.add(upsert(tenantId, "EMPLOYMENT_RATE", "tenant:all", snapshotDate,
                calculateEmploymentRate(tenantId), buildEmploymentDisclaimer()));

        return results;
    }

    private BigDecimal calculateCac(Long tenantId) {
        try {
            BigDecimal totalCost = jdbcTemplate.queryForObject("""
                    SELECT COALESCE(SUM(amount), 0) FROM crm.channel_cost
                    WHERE tenant_id = ? AND deleted = 0
                    """, BigDecimal.class, tenantId);
            Long leadCount = eventFactMapper.selectCount(new LambdaQueryWrapper<com.aitrain.platform.bi.domain.entity.EventFact>()
                    .eq(com.aitrain.platform.bi.domain.entity.EventFact::getTenantId, tenantId)
                    .eq(com.aitrain.platform.bi.domain.entity.EventFact::getEventType, "lead.created")
                    .eq(com.aitrain.platform.bi.domain.entity.EventFact::getDeleted, 0));
            if (leadCount == null || leadCount == 0) {
                return BigDecimal.ZERO;
            }
            return totalCost.divide(BigDecimal.valueOf(leadCount), 2, RoundingMode.HALF_UP);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private BigDecimal calculateLeadConversionRate(Long tenantId) {
        Long leads = countEvents(tenantId, "lead.created");
        Long orders = countEvents(tenantId, "order.paid");
        return rate(orders, leads);
    }

    private BigDecimal calculateCompletionRate(Long tenantId) {
        try {
            Integer completed = jdbcTemplate.queryForObject("""
                    SELECT COUNT(*) FROM student.student
                    WHERE tenant_id = ? AND enrollment_status = 'COMPLETED' AND deleted = 0
                    """, Integer.class, tenantId);
            Integer studying = jdbcTemplate.queryForObject("""
                    SELECT COUNT(*) FROM student.student
                    WHERE tenant_id = ? AND enrollment_status IN ('STUDYING','COMPLETED') AND deleted = 0
                    """, Integer.class, tenantId);
            return rate(completed != null ? completed.longValue() : 0L,
                    studying != null ? studying.longValue() : 0L);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private BigDecimal calculateRefundRate(Long tenantId) {
        Long refunds = countEvents(tenantId, "refund.approved");
        Long orders = countEvents(tenantId, "order.paid");
        return rate(refunds, orders);
    }

    private BigDecimal calculateEmploymentRate(Long tenantId) {
        try {
            Integer graduated = jdbcTemplate.queryForObject("""
                    SELECT COUNT(*) FROM student.student
                    WHERE tenant_id = ? AND enrollment_status = 'COMPLETED' AND deleted = 0
                    """, Integer.class, tenantId);
            Integer employed = jdbcTemplate.queryForObject("""
                    SELECT COUNT(*) FROM career.employment_record
                    WHERE tenant_id = ? AND verified = TRUE AND employment_type != 'INTERN' AND deleted = 0
                    """, Integer.class, tenantId);
            return rate(employed != null ? employed.longValue() : 0L,
                    graduated != null ? graduated.longValue() : 0L);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private Long countEvents(Long tenantId, String eventType) {
        Long count = eventFactMapper.selectCount(new LambdaQueryWrapper<com.aitrain.platform.bi.domain.entity.EventFact>()
                .eq(com.aitrain.platform.bi.domain.entity.EventFact::getTenantId, tenantId)
                .eq(com.aitrain.platform.bi.domain.entity.EventFact::getEventType, eventType)
                .eq(com.aitrain.platform.bi.domain.entity.EventFact::getDeleted, 0));
        return count != null ? count : 0L;
    }

    private BigDecimal rate(Long numerator, Long denominator) {
        if (denominator == null || denominator == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(numerator != null ? numerator : 0L)
                .divide(BigDecimal.valueOf(denominator), 4, RoundingMode.HALF_UP);
    }

    private String buildEmploymentDisclaimer() {
        try {
            return objectMapper.writeValueAsString(Map.of(
                    "disclaimer", "以上就业数据仅为本机构跟踪统计结果，不代表对未来就业的承诺。"
            ));
        } catch (Exception e) {
            return "{}";
        }
    }

    private MetricSnapshot upsert(Long tenantId, String code, String dimensionKey,
                                  LocalDate date, BigDecimal value, String extraJson) {
        MetricSnapshot snapshot = metricSnapshotMapper.selectOne(new LambdaQueryWrapper<MetricSnapshot>()
                .eq(MetricSnapshot::getTenantId, tenantId)
                .eq(MetricSnapshot::getMetricCode, code)
                .eq(MetricSnapshot::getDimensionKey, dimensionKey)
                .eq(MetricSnapshot::getSnapshotDate, date)
                .eq(MetricSnapshot::getDeleted, 0)
                .last("LIMIT 1"));

        if (snapshot == null) {
            snapshot = new MetricSnapshot();
            snapshot.setTenantId(tenantId);
            snapshot.setMetricCode(code);
            snapshot.setDimensionKey(dimensionKey);
            snapshot.setSnapshotDate(date);
        }
        snapshot.setMetricValue(value);
        snapshot.setExtraJson(extraJson);

        if (snapshot.getId() == null) {
            metricSnapshotMapper.insert(snapshot);
        } else {
            metricSnapshotMapper.updateById(snapshot);
        }
        return snapshot;
    }
}
