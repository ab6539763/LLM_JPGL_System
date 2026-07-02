package com.aitrain.platform.crm.interfaces.controller;

import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.core.result.Result;
import com.aitrain.platform.crm.application.FollowApplicationService;
import com.aitrain.platform.crm.application.LeadApplicationService;
import com.aitrain.platform.crm.application.OpportunityApplicationService;
import com.aitrain.platform.crm.interfaces.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "CRM-线索管理")
@RestController
@RequestMapping("/api/v1/crm/leads")
@RequiredArgsConstructor
public class LeadController {

    private final LeadApplicationService leadApplicationService;
    private final FollowApplicationService followApplicationService;
    private final OpportunityApplicationService opportunityApplicationService;

    @Operation(summary = "线索分页列表")
    @GetMapping
    @PreAuthorize("hasAuthority('crm:lead:list')")
    public Result<PageResult<LeadVO>> list(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) String poolType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        return Result.success(leadApplicationService.listLeads(pageNum, pageSize, poolType, status, keyword));
    }

    @Operation(summary = "线索详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:lead:list')")
    public Result<LeadVO> get(@PathVariable Long id) {
        return Result.success(leadApplicationService.getLead(id));
    }

    @Operation(summary = "创建线索")
    @PostMapping
    @PreAuthorize("hasAuthority('crm:lead:create')")
    public Result<LeadVO> create(@Valid @RequestBody CreateLeadRequest request) {
        return Result.success(leadApplicationService.createLead(request));
    }

    @Operation(summary = "分配线索")
    @PostMapping("/assign")
    @PreAuthorize("hasAuthority('crm:lead:assign')")
    public Result<LeadVO> assign(@Valid @RequestBody AssignLeadRequest request) {
        return Result.success(leadApplicationService.assignLead(request));
    }

    @Operation(summary = "公海领取线索")
    @PostMapping("/{id}/claim")
    @PreAuthorize("hasAuthority('crm:lead:assign')")
    public Result<LeadVO> claim(@PathVariable Long id) {
        return Result.success(leadApplicationService.claimFromPublicPool(id));
    }

    @Operation(summary = "添加跟进记录")
    @PostMapping("/follow")
    @PreAuthorize("hasAuthority('crm:lead:follow')")
    public Result<Void> follow(@Valid @RequestBody CreateFollowRequest request) {
        followApplicationService.addFollowRecord(request);
        return Result.success();
    }

    @Operation(summary = "线索转化（创建客户+商机）")
    @PostMapping("/convert")
    @PreAuthorize("hasAuthority('crm:lead:convert')")
    public Result<OpportunityVO> convert(@Valid @RequestBody ConvertLeadRequest request) {
        return Result.success(opportunityApplicationService.convertLead(request));
    }
}
