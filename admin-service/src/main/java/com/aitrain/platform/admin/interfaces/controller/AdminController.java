package com.aitrain.platform.admin.interfaces.controller;

import com.aitrain.platform.admin.application.*;
import com.aitrain.platform.admin.interfaces.dto.*;
import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.core.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "系统管理")
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final TenantApplicationService tenantApplicationService;
    private final DictApplicationService dictApplicationService;
    private final ConfigApplicationService configApplicationService;
    private final ComplianceRuleApplicationService complianceRuleApplicationService;
    private final AuditLogApplicationService auditLogApplicationService;

    @Operation(summary = "当前租户信息")
    @GetMapping("/tenant/current")
    @PreAuthorize("hasAuthority('admin:tenant:view')")
    public Result<TenantVO> currentTenant() {
        return Result.success(tenantApplicationService.getCurrent());
    }

    @Operation(summary = "租户列表")
    @GetMapping("/tenants")
    @PreAuthorize("hasAuthority('admin:tenant:list')")
    public Result<List<TenantVO>> listTenants() {
        return Result.success(tenantApplicationService.listAll());
    }

    @Operation(summary = "字典列表")
    @GetMapping("/dicts")
    @PreAuthorize("hasAuthority('admin:dict:list')")
    public Result<List<DictVO>> listDicts() {
        return Result.success(dictApplicationService.listDicts());
    }

    @Operation(summary = "创建字典")
    @PostMapping("/dicts")
    @PreAuthorize("hasAuthority('admin:dict:create')")
    public Result<DictVO> createDict(@Valid @RequestBody CreateDictRequest request) {
        return Result.success(dictApplicationService.createDict(request));
    }

    @Operation(summary = "字典项列表")
    @GetMapping("/dicts/{dictId}/items")
    @PreAuthorize("hasAuthority('admin:dict:list')")
    public Result<List<DictItemVO>> listDictItems(@PathVariable Long dictId) {
        return Result.success(dictApplicationService.listItems(dictId));
    }

    @Operation(summary = "按编码查询字典项")
    @GetMapping("/dicts/code/{dictCode}/items")
    @PreAuthorize("hasAuthority('admin:dict:list')")
    public Result<List<DictItemVO>> listDictItemsByCode(@PathVariable String dictCode) {
        return Result.success(dictApplicationService.listItemsByCode(dictCode));
    }

    @Operation(summary = "新增字典项")
    @PostMapping("/dicts/{dictId}/items")
    @PreAuthorize("hasAuthority('admin:dict:create')")
    public Result<DictItemVO> addDictItem(@PathVariable Long dictId,
                                          @Valid @RequestBody CreateDictItemRequest request) {
        return Result.success(dictApplicationService.addItem(dictId, request));
    }

    @Operation(summary = "系统参数列表")
    @GetMapping("/configs")
    @PreAuthorize("hasAuthority('admin:config:list')")
    public Result<List<ConfigVO>> listConfigs() {
        return Result.success(configApplicationService.listConfigs());
    }

    @Operation(summary = "更新系统参数")
    @PutMapping("/configs/{key}")
    @PreAuthorize("hasAuthority('admin:config:update')")
    public Result<ConfigVO> updateConfig(@PathVariable String key,
                                         @Valid @RequestBody UpdateConfigRequest request) {
        return Result.success(configApplicationService.update(key, request));
    }

    @Operation(summary = "合规规则列表")
    @GetMapping("/compliance-rules")
    @PreAuthorize("hasAuthority('admin:compliance:list')")
    public Result<List<ComplianceRuleVO>> listComplianceRules(@RequestParam(required = false) String ruleType) {
        return Result.success(complianceRuleApplicationService.listRules(ruleType));
    }

    @Operation(summary = "创建合规规则")
    @PostMapping("/compliance-rules")
    @PreAuthorize("hasAuthority('admin:compliance:create')")
    public Result<ComplianceRuleVO> createComplianceRule(@Valid @RequestBody CreateComplianceRuleRequest request) {
        return Result.success(complianceRuleApplicationService.create(request));
    }

    @Operation(summary = "更新合规规则")
    @PutMapping("/compliance-rules/{id}")
    @PreAuthorize("hasAuthority('admin:compliance:update')")
    public Result<ComplianceRuleVO> updateComplianceRule(@PathVariable Long id,
                                                          @RequestBody UpdateComplianceRuleRequest request) {
        return Result.success(complianceRuleApplicationService.update(id, request));
    }

    @Operation(summary = "审计日志查询")
    @GetMapping("/audit-logs")
    @PreAuthorize("hasAuthority('admin:audit:list')")
    public Result<PageResult<AuditLogVO>> listAuditLogs(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return Result.success(auditLogApplicationService.list(pageNum, pageSize, module, action, from, to));
    }
}
