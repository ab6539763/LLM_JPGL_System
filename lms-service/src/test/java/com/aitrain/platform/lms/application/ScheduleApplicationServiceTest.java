package com.aitrain.platform.lms.application;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.lms.domain.entity.Schedule;
import com.aitrain.platform.lms.domain.service.ScheduleConflictDetector;
import com.aitrain.platform.lms.infrastructure.mapper.AttendanceMapper;
import com.aitrain.platform.lms.infrastructure.mapper.LessonConsumptionMapper;
import com.aitrain.platform.lms.infrastructure.mapper.ScheduleMapper;
import com.aitrain.platform.lms.interfaces.dto.CreateScheduleRequest;
import com.aitrain.platform.lms.interfaces.dto.MarkAttendanceRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleApplicationServiceTest {

    @Mock
    private ScheduleMapper scheduleMapper;
    @Mock
    private AttendanceMapper attendanceMapper;
    @Mock
    private LessonConsumptionMapper lessonConsumptionMapper;
    @Mock
    private ScheduleConflictDetector conflictDetector;
    @Mock
    private DomainEventPublisher eventPublisher;
    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private ScheduleApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void listByClass_returnsSchedules() {
        Schedule schedule = new Schedule();
        schedule.setId(1L);
        when(scheduleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(schedule));

        assertThat(service.listByClass(10L)).hasSize(1);
    }

    @Test
    void createSchedule_insertsRecord() {
        CreateScheduleRequest request = new CreateScheduleRequest();
        request.setClassId(10L);
        request.setLessonIndex(1);
        request.setTeacherId(100L);
        request.setStartTime(LocalDateTime.now().plusDays(1));
        request.setEndTime(LocalDateTime.now().plusDays(1).plusHours(2));
        request.setLessonHours(new BigDecimal("2"));

        when(scheduleMapper.insert(any(Schedule.class))).thenAnswer(inv -> {
            Schedule s = inv.getArgument(0);
            s.setId(1L);
            return 1;
        });

        var vo = service.createSchedule(request);
        assertThat(vo.getId()).isEqualTo(1L);
        verify(conflictDetector).checkConflict(any(), any(), any(), any(), isNull());
    }

    @Test
    void markAttendance_scheduleNotFound() {
        when(scheduleMapper.selectById(99L)).thenReturn(null);
        MarkAttendanceRequest request = new MarkAttendanceRequest();
        request.setScheduleId(99L);
        assertThatThrownBy(() -> service.markAttendance(request))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void markAttendance_presentPublishesLessonConsumed() {
        Schedule schedule = new Schedule();
        schedule.setId(1L);
        schedule.setClassId(10L);
        schedule.setLessonIndex(1);
        schedule.setLessonHours(new BigDecimal("2"));
        when(scheduleMapper.selectById(1L)).thenReturn(schedule);
        when(attendanceMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(lessonConsumptionMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(jdbcTemplate.queryForObject(contains("order_amount"), eq(BigDecimal.class), anyLong()))
                .thenReturn(new BigDecimal("19800"));
        when(jdbcTemplate.queryForObject(contains("total_lessons"), eq(Integer.class), anyLong()))
                .thenReturn(48);

        MarkAttendanceRequest request = new MarkAttendanceRequest();
        request.setScheduleId(1L);
        request.setStudentId(100L);
        request.setStatus("PRESENT");

        service.markAttendance(request);

        verify(lessonConsumptionMapper).insert(any(com.aitrain.platform.lms.domain.entity.LessonConsumption.class));
        verify(eventPublisher).publish(any());
    }
}
