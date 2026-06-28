package com.aitrain.platform.student.interfaces.controller;

import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.core.result.Result;
import com.aitrain.platform.student.application.StudentApplicationService;
import com.aitrain.platform.student.interfaces.dto.EnrollClassRequest;
import com.aitrain.platform.student.interfaces.dto.StudentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "学员管理")
@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentApplicationService studentApplicationService;

    @Operation(summary = "学员分页列表")
    @GetMapping
    @PreAuthorize("hasAuthority('student:list')")
    public Result<PageResult<StudentVO>> list(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        return Result.success(studentApplicationService.listStudents(pageNum, pageSize, status, keyword));
    }

    @Operation(summary = "学员详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('student:view')")
    public Result<StudentVO> get(@PathVariable Long id) {
        return Result.success(studentApplicationService.getStudent(id));
    }

    @Operation(summary = "学员分班")
    @PostMapping("/enroll")
    @PreAuthorize("hasAuthority('student:enroll')")
    public Result<StudentVO> enroll(@Valid @RequestBody EnrollClassRequest request) {
        return Result.success(studentApplicationService.enrollClass(request));
    }
}
