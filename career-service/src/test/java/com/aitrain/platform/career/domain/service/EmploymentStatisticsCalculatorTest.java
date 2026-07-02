package com.aitrain.platform.career.domain.service;

import com.aitrain.platform.career.infrastructure.mapper.EmploymentRecordMapper;
import com.aitrain.platform.common.tenant.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmploymentStatisticsCalculatorTest {

    @Mock
    private JdbcTemplate jdbcTemplate;
    @Mock
    private EmploymentRecordMapper employmentRecordMapper;

    @InjectMocks
    private EmploymentStatisticsCalculator calculator;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void calculate_employmentRate() {
        when(jdbcTemplate.queryForObject(anyString(), eq(Integer.class), eq(1001L))).thenReturn(10);
        when(employmentRecordMapper.selectCount(any())).thenReturn(7L);

        var result = calculator.calculate("2026-Q2");

        assertThat(result.totalGraduated()).isEqualTo(10);
        assertThat(result.totalEmployed()).isEqualTo(7);
        assertThat(result.employmentRate()).isEqualByComparingTo("0.7000");
        assertThat(result.disclaimer()).contains("不代表对未来就业的承诺");
    }
}
