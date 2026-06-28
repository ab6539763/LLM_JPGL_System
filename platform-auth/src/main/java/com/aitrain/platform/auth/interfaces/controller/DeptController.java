package com.aitrain.platform.auth.interfaces.controller;

import com.aitrain.platform.auth.application.DeptApplicationService;
import com.aitrain.platform.auth.interfaces.dto.CreateDeptRequest;
import com.aitrain.platform.auth.interfaces.dto.DeptTreeVO;
import com.aitrain.platform.common.core.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "组织架构")
@RestController
@RequestMapping("/api/v1/auth/depts")
@RequiredArgsConstructor
public class DeptController {

    private final DeptApplicationService deptApplicationService;

    @Operation(summary = "部门树")
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('auth:dept:list')")
    public Result<List<DeptTreeVO>> tree() {
        return Result.success(deptApplicationService.getDeptTree());
    }

    @Operation(summary = "创建部门")
    @PostMapping
    @PreAuthorize("hasAuthority('auth:dept:create')")
    public Result<DeptTreeVO> create(@Valid @RequestBody CreateDeptRequest request) {
        return Result.success(deptApplicationService.createDept(request));
    }
}
