package com.aitrain.platform.career.interfaces.controller;

import com.aitrain.platform.career.application.*;
import com.aitrain.platform.career.interfaces.dto.*;
import com.aitrain.platform.common.core.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "就业服务")
@RestController
@RequestMapping("/api/v1/career")
@RequiredArgsConstructor
public class CareerController {

    private final CompanyApplicationService companyApplicationService;
    private final JobApplicationService jobApplicationService;
    private final JobApplyApplicationService jobApplyApplicationService;
    private final EmploymentApplicationService employmentApplicationService;
    private final EmploymentStatisticsApplicationService statisticsApplicationService;

    @Operation(summary = "企业列表")
    @GetMapping("/companies")
    @PreAuthorize("hasAuthority('career:company:list')")
    public Result<List<CompanyVO>> listCompanies() {
        return Result.success(companyApplicationService.listCompanies());
    }

    @Operation(summary = "创建企业")
    @PostMapping("/companies")
    @PreAuthorize("hasAuthority('career:company:create')")
    public Result<CompanyVO> createCompany(@Valid @RequestBody CreateCompanyRequest request) {
        return Result.success(companyApplicationService.create(request));
    }

    @Operation(summary = "岗位列表")
    @GetMapping("/jobs")
    @PreAuthorize("hasAuthority('career:job:list')")
    public Result<List<JobPostingVO>> listJobs(@RequestParam(required = false) String status) {
        return Result.success(jobApplicationService.listJobs(status));
    }

    @Operation(summary = "发布岗位")
    @PostMapping("/jobs")
    @PreAuthorize("hasAuthority('career:job:create')")
    public Result<JobPostingVO> createJob(@Valid @RequestBody CreateJobRequest request) {
        return Result.success(jobApplicationService.create(request));
    }

    @Operation(summary = "投递岗位")
    @PostMapping("/applications")
    @PreAuthorize("hasAuthority('career:application:apply')")
    public Result<JobApplicationVO> apply(@Valid @RequestBody ApplyJobRequest request) {
        return Result.success(jobApplyApplicationService.apply(request));
    }

    @Operation(summary = "更新投递状态")
    @PatchMapping("/applications/{id}/status")
    @PreAuthorize("hasAuthority('career:application:manage')")
    public Result<JobApplicationVO> updateStatus(@PathVariable Long id,
                                                  @Valid @RequestBody UpdateApplicationStatusRequest request) {
        return Result.success(jobApplyApplicationService.updateStatus(id, request));
    }

    @Operation(summary = "学员投递记录")
    @GetMapping("/applications")
    @PreAuthorize("hasAuthority('career:application:apply')")
    public Result<List<JobApplicationVO>> listApplications(@RequestParam Long studentId) {
        return Result.success(jobApplyApplicationService.listByStudent(studentId));
    }

    @Operation(summary = "就业登记")
    @PostMapping("/employment-records")
    @PreAuthorize("hasAuthority('career:employment:record')")
    public Result<EmploymentRecordVO> createEmployment(@Valid @RequestBody CreateEmploymentRecordRequest request) {
        return Result.success(employmentApplicationService.create(request));
    }

    @Operation(summary = "核实就业")
    @PostMapping("/employment-records/{id}/verify")
    @PreAuthorize("hasAuthority('career:employment:verify')")
    public Result<EmploymentRecordVO> verifyEmployment(@PathVariable Long id,
                                                        @Valid @RequestBody VerifyEmploymentRequest request) {
        return Result.success(employmentApplicationService.verify(id, request));
    }

    @Operation(summary = "学员就业记录")
    @GetMapping("/employment-records")
    @PreAuthorize("hasAuthority('career:employment:record')")
    public Result<List<EmploymentRecordVO>> listEmployment(@RequestParam Long studentId) {
        return Result.success(employmentApplicationService.listByStudent(studentId));
    }

    @Operation(summary = "就业统计列表")
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('career:stat:view')")
    public Result<List<EmploymentStatisticsVO>> listStatistics() {
        return Result.success(statisticsApplicationService.list());
    }

    @Operation(summary = "生成就业统计")
    @PostMapping("/statistics/generate")
    @PreAuthorize("hasAuthority('career:stat:generate')")
    public Result<EmploymentStatisticsVO> generateStatistics(@Valid @RequestBody GenerateStatisticsRequest request) {
        return Result.success(statisticsApplicationService.generate(request));
    }
}
