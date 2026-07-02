package com.aitrain.platform.bi.application;

import com.aitrain.platform.bi.domain.entity.MetricDefinition;
import com.aitrain.platform.bi.domain.entity.MetricSnapshot;
import com.aitrain.platform.bi.domain.service.MetricSnapshotCalculator;
import com.aitrain.platform.bi.infrastructure.mapper.EventFactMapper;
import com.aitrain.platform.bi.infrastructure.mapper.MetricDefinitionMapper;
import com.aitrain.platform.bi.infrastructure.mapper.MetricSnapshotMapper;
import com.aitrain.platform.bi.interfaces.dto.GenerateSnapshotRequest;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MetricApplicationServiceTest {

    @Mock
    private MetricDefinitionMapper metricDefinitionMapper;
    @Mock
    private MetricSnapshotMapper metricSnapshotMapper;
    @Mock
    private EventFactMapper eventFactMapper;
    @Mock
    private MetricSnapshotCalculator snapshotCalculator;

    @InjectMocks
    private MetricApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void listDefinitions_returnsActiveMetrics() {
        MetricDefinition def = new MetricDefinition();
        def.setMetricCode("CAC");
        def.setMetricName("获客成本");
        def.setStatus(1);
        when(metricDefinitionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(def));

        assertThat(service.listDefinitions()).hasSize(1);
    }

    @Test
    void generateSnapshots_delegatesToCalculator() {
        MetricSnapshot snapshot = new MetricSnapshot();
        snapshot.setMetricCode("CAC");
        snapshot.setMetricValue(BigDecimal.TEN);
        when(snapshotCalculator.generate(any(LocalDate.class))).thenReturn(List.of(snapshot));

        var result = service.generateSnapshots(new GenerateSnapshotRequest());

        assertThat(result).hasSize(1);
        verify(snapshotCalculator).generate(any(LocalDate.class));
    }

    @Test
    void getDashboardOverview_buildsKpiMap() {
        MetricDefinition def = new MetricDefinition();
        def.setMetricCode("EMPLOYMENT_RATE");
        when(metricDefinitionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(def));

        MetricSnapshot latest = new MetricSnapshot();
        latest.setMetricCode("EMPLOYMENT_RATE");
        latest.setMetricValue(new BigDecimal("0.85"));
        when(metricSnapshotMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(latest);

        var overview = service.getDashboardOverview();

        assertThat(overview.getKpis()).containsKey("EMPLOYMENT_RATE");
    }

    @Test
    void listEventFacts_returnsPage() {
        Page<com.aitrain.platform.bi.domain.entity.EventFact> page = new Page<>(1, 20);
        page.setRecords(List.of());
        page.setTotal(0);
        when(eventFactMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        var result = service.listEventFacts(1, 20, "order.paid");

        assertThat(result.getTotal()).isZero();
    }
}
