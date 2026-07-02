package com.aitrain.platform.lms.application;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.domain.event.integration.CourseCompletedEvent;
import com.aitrain.platform.common.domain.event.integration.LessonConsumedEvent;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.lms.domain.entity.Attendance;
import com.aitrain.platform.lms.domain.entity.LessonConsumption;
import com.aitrain.platform.lms.domain.entity.Schedule;
import com.aitrain.platform.lms.domain.service.ScheduleConflictDetector;
import com.aitrain.platform.lms.infrastructure.mapper.AttendanceMapper;
import com.aitrain.platform.lms.infrastructure.mapper.LessonConsumptionMapper;
import com.aitrain.platform.lms.infrastructure.mapper.ScheduleMapper;
import com.aitrain.platform.lms.interfaces.dto.CreateScheduleRequest;
import com.aitrain.platform.lms.interfaces.dto.MarkAttendanceRequest;
import com.aitrain.platform.lms.interfaces.dto.ScheduleVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScheduleApplicationService {

    private final ScheduleMapper scheduleMapper;
    private final AttendanceMapper attendanceMapper;
    private final LessonConsumptionMapper lessonConsumptionMapper;
    private final ScheduleConflictDetector conflictDetector;
    private final DomainEventPublisher eventPublisher;
    private final JdbcTemplate jdbcTemplate;

    public List<ScheduleVO> listByClass(Long classId) {
        return scheduleMapper.selectList(new LambdaQueryWrapper<Schedule>()
                        .eq(Schedule::getTenantId, TenantContext.getTenantId())
                        .eq(Schedule::getClassId, classId)
                        .eq(Schedule::getDeleted, 0)
                        .orderByAsc(Schedule::getLessonIndex))
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    @Transactional
    public ScheduleVO createSchedule(CreateScheduleRequest request) {
        conflictDetector.checkConflict(request.getTeacherId(), request.getClassroomId(),
                request.getStartTime(), request.getEndTime(), null);

        Schedule schedule = new Schedule();
        schedule.setTenantId(TenantContext.getTenantId());
        schedule.setClassId(request.getClassId());
        schedule.setLessonIndex(request.getLessonIndex());
        schedule.setTeacherId(request.getTeacherId());
        schedule.setClassroomId(request.getClassroomId());
        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());
        schedule.setLessonHours(request.getLessonHours());
        schedule.setStatus("SCHEDULED");
        scheduleMapper.insert(schedule);
        return toVO(schedule);
    }

    @Transactional
    public void markAttendance(MarkAttendanceRequest request) {
        Schedule schedule = scheduleMapper.selectById(request.getScheduleId());
        if (schedule == null) {
            throw new BusinessException(ErrorCode.SCHEDULE_NOT_FOUND);
        }

        Long exists = attendanceMapper.selectCount(new LambdaQueryWrapper<Attendance>()
                .eq(Attendance::getScheduleId, request.getScheduleId())
                .eq(Attendance::getStudentId, request.getStudentId())
                .eq(Attendance::getDeleted, 0));
        if (exists > 0) {
            throw new BusinessException(ErrorCode.ATTENDANCE_EXISTS);
        }

        Attendance attendance = new Attendance();
        attendance.setTenantId(TenantContext.getTenantId());
        attendance.setScheduleId(request.getScheduleId());
        attendance.setStudentId(request.getStudentId());
        attendance.setStatus(request.getStatus());
        attendance.setCheckInAt(LocalDateTime.now());
        attendanceMapper.insert(attendance);

        if ("PRESENT".equals(request.getStatus())) {
            recordLessonConsumption(schedule, request.getStudentId());
        }
    }

    private void recordLessonConsumption(Schedule schedule, Long studentId) {
        String idempotentKey = studentId + ":" + schedule.getId() + ":" + schedule.getLessonIndex();
        Long dup = lessonConsumptionMapper.selectCount(new LambdaQueryWrapper<LessonConsumption>()
                .eq(LessonConsumption::getIdempotentKey, idempotentKey));
        if (dup > 0) {
            return;
        }

        BigDecimal unitAmount = calculateUnitAmount(studentId, schedule.getClassId());

        LessonConsumption consumption = new LessonConsumption();
        consumption.setTenantId(TenantContext.getTenantId());
        consumption.setStudentId(studentId);
        consumption.setScheduleId(schedule.getId());
        consumption.setClassId(schedule.getClassId());
        consumption.setLessonIndex(schedule.getLessonIndex());
        consumption.setConsumedHours(schedule.getLessonHours());
        consumption.setConsumedAmount(unitAmount);
        consumption.setFinanceSynced(false);
        consumption.setIdempotentKey(idempotentKey);
        lessonConsumptionMapper.insert(consumption);

        LessonConsumedEvent event = new LessonConsumedEvent();
        event.setConsumptionId(consumption.getId());
        event.setStudentId(studentId);
        event.setScheduleId(schedule.getId());
        event.setLessonIndex(schedule.getLessonIndex());
        event.setConsumedHours(schedule.getLessonHours());
        event.setConsumedAmount(unitAmount);
        event.setIdempotentKey(idempotentKey);
        eventPublisher.publish(event);

        checkCourseCompletion(studentId, schedule.getClassId());
    }

    private void checkCourseCompletion(Long studentId, Long classId) {
        try {
            String status = jdbcTemplate.queryForObject(
                    "SELECT enrollment_status FROM student.student WHERE id = ? AND deleted = 0",
                    String.class, studentId);
            if ("COMPLETED".equals(status)) {
                return;
            }
            Integer consumed = jdbcTemplate.queryForObject("""
                    SELECT COUNT(*) FROM lms.lesson_consumption
                    WHERE student_id = ? AND class_id = ? AND deleted = 0
                    """, Integer.class, studentId, classId);
            Integer total = jdbcTemplate.queryForObject("""
                    SELECT c.total_lessons FROM lms.training_class tc
                    JOIN lms.course c ON tc.course_id = c.id
                    WHERE tc.id = ? AND tc.deleted = 0
                    """, Integer.class, classId);
            if (consumed == null || total == null || consumed < total) {
                return;
            }
            Map<String, Object> info = jdbcTemplate.queryForMap("""
                    SELECT tc.course_id, c.course_name FROM lms.training_class tc
                    JOIN lms.course c ON tc.course_id = c.id
                    WHERE tc.id = ? AND tc.deleted = 0
                    """, classId);

            CourseCompletedEvent completedEvent = new CourseCompletedEvent();
            completedEvent.setStudentId(studentId);
            completedEvent.setClassId(classId);
            completedEvent.setCourseId(((Number) info.get("course_id")).longValue());
            completedEvent.setCourseName((String) info.get("course_name"));
            completedEvent.setTotalLessons(total);
            eventPublisher.publish(completedEvent);
        } catch (Exception e) {
            // 结业检测失败不阻断考勤
        }
    }

    private BigDecimal calculateUnitAmount(Long studentId, Long classId) {
        try {
            BigDecimal orderAmount = jdbcTemplate.queryForObject("""
                    SELECT order_amount FROM student.student WHERE id = ? AND deleted = 0
                    """, BigDecimal.class, studentId);
            Integer totalLessons = jdbcTemplate.queryForObject("""
                    SELECT c.total_lessons FROM lms.training_class tc
                    JOIN lms.course c ON tc.course_id = c.id
                    WHERE tc.id = ? AND tc.deleted = 0
                    """, Integer.class, classId);
            if (orderAmount == null || totalLessons == null || totalLessons == 0) {
                return BigDecimal.ZERO;
            }
            return orderAmount.divide(BigDecimal.valueOf(totalLessons), 2, RoundingMode.HALF_UP);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private ScheduleVO toVO(Schedule schedule) {
        ScheduleVO vo = new ScheduleVO();
        BeanUtils.copyProperties(schedule, vo);
        return vo;
    }
}
