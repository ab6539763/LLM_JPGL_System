package com.aitrain.platform.bi.application;

import com.aitrain.platform.bi.domain.entity.EventFact;
import com.aitrain.platform.bi.domain.entity.MetricDefinition;
import com.aitrain.platform.bi.domain.entity.MetricSnapshot;
import com.aitrain.platform.bi.domain.service.MetricSnapshotCalculator;
import com.aitrain.platform.bi.infrastructure.mapper.EventFactMapper;
import com.aitrain.platform.bi.infrastructure.mapper.MetricDefinitionMapper;
import com.aitrain.platform.bi.infrastructure.mapper.MetricSnapshotMapper;
import com.aitrain.platform.bi.interfaces.dto.*;
import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MetricApplicationService {

    private final MetricDefinitionMapper metricDefinitionMapper;
    private final MetricSnapshotMapper metricSnapshotMapper;
    private final EventFactMapper eventFactMapper;
    private final MetricSnapshotCalculator snapshotCalculator;

    public List<MetricDefinitionVO> listDefinitions() {
        return metricDefinitionMapper.selectList(new LambdaQueryWrapper<MetricDefinition>()
                        .and(w -> w.eq(MetricDefinition::getTenantId, TenantContext.getTenantId())
                                .or().isNull(MetricDefinition::getTenantId))
                        .eq(MetricDefinition::getStatus, 1)
                        .eq(MetricDefinition::getDeleted, 0))
                .stream().map(def -> {
                    MetricDefinitionVO vo = new MetricDefinitionVO();
                    BeanUtils.copyProperties(def, vo);
                    return vo;
                }).collect(Collectors.toList());
    }

    public List<MetricSnapshotVO> listSnapshots(String metricCode, LocalDate from, LocalDate to) {
        LambdaQueryWrapper<MetricSnapshot> wrapper = new LambdaQueryWrapper<MetricSnapshot>()
                .eq(MetricSnapshot::getTenantId, TenantContext.getTenantId())
                .eq(MetricSnapshot::getDeleted, 0)
                .orderByAsc(MetricSnapshot::getSnapshotDate);
        if (metricCode != null && !metricCode.isBlank()) {
            wrapper.eq(MetricSnapshot::getMetricCode, metricCode);
        }
        if (from != null) {
            wrapper.ge(MetricSnapshot::getSnapshotDate, from);
        }
        if (to != null) {
            wrapper.le(MetricSnapshot::getSnapshotDate, to);
        }
        return metricSnapshotMapper.selectList(wrapper).stream().map(s -> {
            MetricSnapshotVO vo = new MetricSnapshotVO();
            BeanUtils.copyProperties(s, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Transactional
    public List<MetricSnapshotVO> generateSnapshots(GenerateSnapshotRequest request) {
        LocalDate date = request.getSnapshotDate() != null ? request.getSnapshotDate() : LocalDate.now();
        return snapshotCalculator.generate(date).stream().map(s -> {
            MetricSnapshotVO vo = new MetricSnapshotVO();
            BeanUtils.copyProperties(s, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    public DashboardOverviewVO getDashboardOverview() {
        LocalDate today = LocalDate.now();
        List<MetricDefinition> defs = metricDefinitionMapper.selectList(new LambdaQueryWrapper<MetricDefinition>()
                .and(w -> w.eq(MetricDefinition::getTenantId, TenantContext.getTenantId())
                        .or().isNull(MetricDefinition::getTenantId))
                .eq(MetricDefinition::getStatus, 1)
                .eq(MetricDefinition::getDeleted, 0));

        Map<String, MetricSnapshotVO> kpis = new LinkedHashMap<>();
        for (MetricDefinition def : defs) {
            MetricSnapshot latest = metricSnapshotMapper.selectOne(new LambdaQueryWrapper<MetricSnapshot>()
                    .eq(MetricSnapshot::getTenantId, TenantContext.getTenantId())
                    .eq(MetricSnapshot::getMetricCode, def.getMetricCode())
                    .eq(MetricSnapshot::getDimensionKey, "tenant:all")
                    .le(MetricSnapshot::getSnapshotDate, today)
                    .eq(MetricSnapshot::getDeleted, 0)
                    .orderByDesc(MetricSnapshot::getSnapshotDate)
                    .last("LIMIT 1"));
            if (latest != null) {
                MetricSnapshotVO vo = new MetricSnapshotVO();
                BeanUtils.copyProperties(latest, vo);
                kpis.put(def.getMetricCode(), vo);
            }
        }

        DashboardOverviewVO overview = new DashboardOverviewVO();
        overview.setSnapshotDate(today);
        overview.setKpis(kpis);
        return overview;
    }

    public PageResult<EventFactVO> listEventFacts(long pageNum, long pageSize, String eventType) {
        LambdaQueryWrapper<EventFact> wrapper = new LambdaQueryWrapper<EventFact>()
                .eq(EventFact::getTenantId, TenantContext.getTenantId())
                .eq(EventFact::getDeleted, 0)
                .orderByDesc(EventFact::getEventTime);
        if (eventType != null && !eventType.isBlank()) {
            wrapper.eq(EventFact::getEventType, eventType);
        }
        Page<EventFact> page = eventFactMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        List<EventFactVO> list = page.getRecords().stream().map(f -> {
            EventFactVO vo = new EventFactVO();
            BeanUtils.copyProperties(f, vo);
            return vo;
        }).collect(Collectors.toList());
        return PageResult.of(list, page.getTotal(), pageNum, pageSize);
    }
}
