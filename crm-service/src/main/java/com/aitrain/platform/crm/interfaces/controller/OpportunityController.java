package com.aitrain.platform.crm.interfaces.controller;

import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.core.result.Result;
import com.aitrain.platform.crm.application.OpportunityApplicationService;
import com.aitrain.platform.crm.interfaces.dto.OpportunityVO;
import com.aitrain.platform.crm.interfaces.dto.UpdateOpportunityStageRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "CRM-商机管理")
@RestController
@RequestMapping("/api/v1/crm/opportunities")
@RequiredArgsConstructor
public class OpportunityController {

    private final OpportunityApplicationService opportunityApplicationService;

    @Operation(summary = "商机分页列表")
    @GetMapping
    @PreAuthorize("hasAuthority('crm:opportunity:list')")
    public Result<PageResult<OpportunityVO>> list(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) String stage) {
        return Result.success(opportunityApplicationService.listOpportunities(pageNum, pageSize, stage));
    }

    @Operation(summary = "更新商机阶段")
    @PutMapping("/stage")
    @PreAuthorize("hasAuthority('crm:opportunity:update')")
    public Result<OpportunityVO> updateStage(@Valid @RequestBody UpdateOpportunityStageRequest request) {
        return Result.success(opportunityApplicationService.updateStage(request));
    }
}
