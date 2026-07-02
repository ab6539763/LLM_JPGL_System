package com.aitrain.platform.bi.domain.service;

import com.aitrain.platform.bi.domain.entity.EventFact;
import com.aitrain.platform.bi.domain.entity.MetricSnapshot;
import com.aitrain.platform.bi.infrastructure.mapper.EventFactMapper;
import com.aitrain.platform.bi.infrastructure.mapper.MetricSnapshotMapper;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MetricSnapshotCalculatorTest {

    @Mock
    private JdbcTemplate jdbcTemplate;
    @Mock
    private EventFactMapper eventFactMapper;
    @Mock
    private MetricSnapshotMapper metricSnapshotMapper;

    private MetricSnapshotCalculator calculator;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
        calculator = new MetricSnapshotCalculator(
                jdbcTemplate, eventFactMapper, metricSnapshotMapper, new ObjectMapper());
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void generate_producesFiveKpiSnapshots() {
        when(jdbcTemplate.queryForObject(anyString(), eq(BigDecimal.class), anyLong())).thenReturn(BigDecimal.ZERO);
        when(eventFactMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(jdbcTemplate.queryForObject(contains("enrollment_status"), eq(Integer.class), anyLong())).thenReturn(0);
        when(metricSnapshotMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(metricSnapshotMapper.insert(any(MetricSnapshot.class))).thenAnswer(inv -> {
            MetricSnapshot s = inv.getArgument(0);
            s.setId(1L);
            return 1;
        });

        var results = calculator.generate(LocalDate.now());

        assertThat(results).hasSize(5);
        verify(metricSnapshotMapper, times(5)).insert(any(MetricSnapshot.class));
    }

    @Test
    void generate_employmentRateIncludesDisclaimer() {
        when(jdbcTemplate.queryForObject(anyString(), eq(BigDecimal.class), anyLong())).thenReturn(BigDecimal.ZERO);
        when(eventFactMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(10L, 2L, 0L, 0L);
        when(jdbcTemplate.queryForObject(contains("enrollment_status = 'COMPLETED'"), eq(Integer.class), anyLong()))
                .thenReturn(10);
        when(jdbcTemplate.queryForObject(contains("employment_record"), eq(Integer.class), anyLong()))
                .thenReturn(8);
        when(metricSnapshotMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(metricSnapshotMapper.insert(any(MetricSnapshot.class))).thenReturn(1);

        var results = calculator.generate(LocalDate.now());

        MetricSnapshot employment = results.stream()
                .filter(s -> "EMPLOYMENT_RATE".equals(s.getMetricCode()))
                .findFirst()
                .orElseThrow();
        assertThat(employment.getExtraJson()).contains("就业");
    }
}
