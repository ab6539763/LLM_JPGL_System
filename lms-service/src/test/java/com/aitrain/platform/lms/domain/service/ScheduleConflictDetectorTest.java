package com.aitrain.platform.lms.domain.service;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.lms.domain.entity.Schedule;
import com.aitrain.platform.lms.infrastructure.mapper.ScheduleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScheduleConflictDetectorTest {

    @Mock
    private ScheduleMapper scheduleMapper;

    @InjectMocks
    private ScheduleConflictDetector detector;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void checkConflict_teacherOverlap() {
        Schedule existing = new Schedule();
        existing.setId(1L);
        existing.setTeacherId(5L);
        when(scheduleMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(existing))
                .thenReturn(List.of());

        assertThatThrownBy(() -> detector.checkConflict(
                5L, 1L,
                LocalDateTime.of(2026, 3, 1, 10, 0),
                LocalDateTime.of(2026, 3, 1, 12, 0),
                null))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void checkConflict_noOverlap() {
        when(scheduleMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of());

        detector.checkConflict(
                5L, 1L,
                LocalDateTime.of(2026, 3, 1, 14, 0),
                LocalDateTime.of(2026, 3, 1, 16, 0),
                null);
    }
}
