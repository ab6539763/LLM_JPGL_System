package com.aitrain.platform.lms.interfaces.controller;

import com.aitrain.platform.common.core.result.Result;
import com.aitrain.platform.lms.application.AssignmentExamApplicationService;
import com.aitrain.platform.lms.interfaces.dto.CreateAssignmentRequest;
import com.aitrain.platform.lms.interfaces.dto.CreateExamRequest;
import com.aitrain.platform.lms.interfaces.dto.RecordExamScoreRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "LMS-作业测评")
@RestController
@RequestMapping("/api/v1/lms")
@RequiredArgsConstructor
public class AssignmentExamController {

    private final AssignmentExamApplicationService assignmentExamApplicationService;

    @PostMapping("/assignments")
    @PreAuthorize("hasAuthority('lms:assignment:create')")
    public Result<Long> createAssignment(@Valid @RequestBody CreateAssignmentRequest request) {
        return Result.success(assignmentExamApplicationService.createAssignment(request));
    }

    @PostMapping("/exams")
    @PreAuthorize("hasAuthority('lms:exam:create')")
    public Result<Long> createExam(@Valid @RequestBody CreateExamRequest request) {
        return Result.success(assignmentExamApplicationService.createExam(request));
    }

    @PostMapping("/exams/scores")
    @PreAuthorize("hasAuthority('lms:exam:create')")
    public Result<Void> recordScore(@Valid @RequestBody RecordExamScoreRequest request) {
        assignmentExamApplicationService.recordExamScore(request);
        return Result.success();
    }
}
