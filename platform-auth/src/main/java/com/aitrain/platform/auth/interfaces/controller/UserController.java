package com.aitrain.platform.auth.interfaces.controller;

import com.aitrain.platform.auth.application.UserApplicationService;
import com.aitrain.platform.auth.interfaces.dto.CreateUserRequest;
import com.aitrain.platform.auth.interfaces.dto.UserVO;
import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.core.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/api/v1/auth/users")
@RequiredArgsConstructor
public class UserController {

    private final UserApplicationService userApplicationService;

    @Operation(summary = "用户分页列表")
    @GetMapping
    @PreAuthorize("hasAuthority('auth:user:list')")
    public Result<PageResult<UserVO>> list(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.success(userApplicationService.listUsers(pageNum, pageSize, keyword));
    }

    @Operation(summary = "用户详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('auth:user:view')")
    public Result<UserVO> get(@PathVariable Long id) {
        return Result.success(userApplicationService.getUser(id));
    }

    @Operation(summary = "创建用户")
    @PostMapping
    @PreAuthorize("hasAuthority('auth:user:create')")
    public Result<UserVO> create(@Valid @RequestBody CreateUserRequest request) {
        return Result.success(userApplicationService.createUser(request));
    }
}
