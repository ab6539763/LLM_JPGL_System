package com.aitrain.platform.lms.interfaces.controller;

import com.aitrain.platform.common.core.result.Result;
import com.aitrain.platform.lms.application.ScheduleApplicationService;
import com.aitrain.platform.lms.interfaces.dto.CreateScheduleRequest;
import com.aitrain.platform.lms.interfaces.dto.MarkAttendanceRequest;
import com.aitrain.platform.lms.interfaces.dto.ScheduleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "LMS-排课与考勤")
@RestController
@RequestMapping("/api/v1/lms")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleApplicationService scheduleApplicationService;

    @Operation(summary = "班级课表")
    @GetMapping("/classes/{classId}/schedules")
    @PreAuthorize("hasAuthority('lms:class:list')")
    public Result<List<ScheduleVO>> listSchedules(@PathVariable Long classId) {
        return Result.success(scheduleApplicationService.listByClass(classId));
    }

    @Operation(summary = "创建排课")
    @PostMapping("/schedules")
    @PreAuthorize("hasAuthority('lms:schedule:create')")
    public Result<ScheduleVO> createSchedule(@Valid @RequestBody CreateScheduleRequest request) {
        return Result.success(scheduleApplicationService.createSchedule(request));
    }

    @Operation(summary = "考勤点名（出席即课消）")
    @PostMapping("/attendance")
    @PreAuthorize("hasAuthority('lms:attendance:mark')")
    public Result<Void> markAttendance(@Valid @RequestBody MarkAttendanceRequest request) {
        scheduleApplicationService.markAttendance(request);
        return Result.success();
    }
}
