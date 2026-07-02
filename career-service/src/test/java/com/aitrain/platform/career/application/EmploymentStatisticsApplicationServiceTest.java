package com.aitrain.platform.career.application;

import com.aitrain.platform.career.domain.entity.EmploymentStatistics;
import com.aitrain.platform.career.domain.service.EmploymentStatisticsCalculator;
import com.aitrain.platform.career.infrastructure.mapper.EmploymentStatisticsMapper;
import com.aitrain.platform.career.interfaces.dto.GenerateStatisticsRequest;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmploymentStatisticsApplicationServiceTest {

    @Mock
    private EmploymentStatisticsMapper statisticsMapper;
    @Mock
    private EmploymentStatisticsCalculator calculator;

    @InjectMocks
    private EmploymentStatisticsApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void list_returnsStatistics() {
        EmploymentStatistics stats = new EmploymentStatistics();
        stats.setStatPeriod("2026-Q1");
        when(statisticsMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(stats));

        assertThat(service.list()).hasSize(1);
    }

    @Test
    void generate_createsNewStatistics() {
        var result = new EmploymentStatisticsCalculator.StatisticsResult(
                "2026-Q1", 100, 80, new BigDecimal("0.80"), "{}", "免责声明");
        when(calculator.calculate("2026-Q1")).thenReturn(result);
        when(statisticsMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(statisticsMapper.insert(any(EmploymentStatistics.class))).thenAnswer(inv -> {
            EmploymentStatistics s = inv.getArgument(0);
            s.setId(1L);
            return 1;
        });

        GenerateStatisticsRequest request = new GenerateStatisticsRequest();
        request.setStatPeriod("2026-Q1");

        var vo = service.generate(request);
        assertThat(vo.getStatPeriod()).isEqualTo("2026-Q1");
    }
}
