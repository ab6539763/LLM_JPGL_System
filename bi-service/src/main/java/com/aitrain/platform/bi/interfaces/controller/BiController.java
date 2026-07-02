package com.aitrain.platform.bi.interfaces.controller;

import com.aitrain.platform.bi.application.MetricApplicationService;
import com.aitrain.platform.bi.interfaces.dto.*;
import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.core.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "BI 数据看板")
@RestController
@RequestMapping("/api/v1/bi")
@RequiredArgsConstructor
public class BiController {

    private final MetricApplicationService metricApplicationService;

    @Operation(summary = "驾驶舱 KPI 总览")
    @GetMapping("/dashboard/overview")
    @PreAuthorize("hasAuthority('bi:dashboard:view')")
    public Result<DashboardOverviewVO> overview() {
        return Result.success(metricApplicationService.getDashboardOverview());
    }

    @Operation(summary = "指标定义列表")
    @GetMapping("/metrics")
    @PreAuthorize("hasAuthority('bi:metric:list')")
    public Result<List<MetricDefinitionVO>> listMetrics() {
        return Result.success(metricApplicationService.listDefinitions());
    }

    @Operation(summary = "指标快照时序")
    @GetMapping("/metrics/{code}/snapshots")
    @PreAuthorize("hasAuthority('bi:metric:snapshot')")
    public Result<List<MetricSnapshotVO>> snapshots(
            @PathVariable String code,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return Result.success(metricApplicationService.listSnapshots(code, from, to));
    }

    @Operation(summary = "生成指标快照")
    @PostMapping("/snapshots/generate")
    @PreAuthorize("hasAuthority('bi:snapshot:generate')")
    public Result<List<MetricSnapshotVO>> generate(@Valid @RequestBody(required = false) GenerateSnapshotRequest request) {
        return Result.success(metricApplicationService.generateSnapshots(
                request != null ? request : new GenerateSnapshotRequest()));
    }

    @Operation(summary = "事件事实明细")
    @GetMapping("/events")
    @PreAuthorize("hasAuthority('bi:event:list')")
    public Result<PageResult<EventFactVO>> listEvents(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) String eventType) {
        return Result.success(metricApplicationService.listEventFacts(pageNum, pageSize, eventType));
    }
}
