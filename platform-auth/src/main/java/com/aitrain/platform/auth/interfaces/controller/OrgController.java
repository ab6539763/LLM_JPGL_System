package com.aitrain.platform.auth.interfaces.controller;

import com.aitrain.platform.auth.application.OrgApplicationService;
import com.aitrain.platform.auth.interfaces.dto.CampusVO;
import com.aitrain.platform.auth.interfaces.dto.CreateCampusRequest;
import com.aitrain.platform.auth.interfaces.dto.RoleVO;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "校区与角色")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class OrgController {

    private final OrgApplicationService orgApplicationService;

    @Operation(summary = "校区列表")
    @GetMapping("/campuses")
    @PreAuthorize("hasAuthority('auth:campus:list')")
    public Result<List<CampusVO>> listCampuses() {
        return Result.success(orgApplicationService.listCampuses());
    }

    @Operation(summary = "创建校区")
    @PostMapping("/campuses")
    @PreAuthorize("hasAuthority('auth:campus:create')")
    public Result<CampusVO> createCampus(@Valid @RequestBody CreateCampusRequest request) {
        return Result.success(orgApplicationService.createCampus(request));
    }

    @Operation(summary = "角色列表")
    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('auth:role:list')")
    public Result<List<RoleVO>> listRoles() {
        return Result.success(orgApplicationService.listRoles());
    }

    @Operation(summary = "角色详情")
    @GetMapping("/roles/{id}")
    @PreAuthorize("hasAuthority('auth:role:view')")
    public Result<RoleVO> getRole(@PathVariable Long id) {
        return Result.success(orgApplicationService.getRole(id));
    }
}
