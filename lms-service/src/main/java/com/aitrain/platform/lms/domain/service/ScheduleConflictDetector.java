package com.aitrain.platform.lms.domain.service;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.lms.domain.entity.Schedule;
import com.aitrain.platform.lms.infrastructure.mapper.ScheduleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 排课冲突检测：教师、教室时间不可重叠。
 */
@Service
@RequiredArgsConstructor
public class ScheduleConflictDetector {

    private final ScheduleMapper scheduleMapper;

    public void checkConflict(Long teacherId, Long classroomId,
                              LocalDateTime startTime, LocalDateTime endTime, Long excludeScheduleId) {
        Long tenantId = TenantContext.getTenantId();

        if (teacherId != null) {
            List<Schedule> teacherConflicts = scheduleMapper.selectList(buildTimeOverlapQuery(tenantId, startTime, endTime, excludeScheduleId)
                    .eq(Schedule::getTeacherId, teacherId));
            if (!teacherConflicts.isEmpty()) {
                throw new BusinessException(ErrorCode.SCHEDULE_CONFLICT.getCode(), "教师该时段已有课程安排");
            }
        }

        if (classroomId != null) {
            List<Schedule> roomConflicts = scheduleMapper.selectList(buildTimeOverlapQuery(tenantId, startTime, endTime, excludeScheduleId)
                    .eq(Schedule::getClassroomId, classroomId));
            if (!roomConflicts.isEmpty()) {
                throw new BusinessException(ErrorCode.SCHEDULE_CONFLICT.getCode(), "教室该时段已被占用");
            }
        }
    }

    private LambdaQueryWrapper<Schedule> buildTimeOverlapQuery(Long tenantId, LocalDateTime start, LocalDateTime end, Long excludeId) {
        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<Schedule>()
                .eq(Schedule::getTenantId, tenantId)
                .eq(Schedule::getDeleted, 0)
                .ne(Schedule::getStatus, "CANCELLED")
                .lt(Schedule::getStartTime, end)
                .gt(Schedule::getEndTime, start);
        if (excludeId != null) {
            wrapper.ne(Schedule::getId, excludeId);
        }
        return wrapper;
    }
}
