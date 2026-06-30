package com.aitrain.platform.finance.interfaces.controller;

import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.core.result.Result;
import com.aitrain.platform.finance.application.RevenueApplicationService;
import com.aitrain.platform.finance.interfaces.dto.RevenueRecordVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "收入确认")
@RestController
@RequestMapping("/api/v1/finance/revenue")
@RequiredArgsConstructor
public class RevenueController {

    private final RevenueApplicationService revenueApplicationService;

    @Operation(summary = "收入确认记录列表")
    @GetMapping("/records")
    @PreAuthorize("hasAuthority('finance:revenue:list')")
    public Result<PageResult<RevenueRecordVO>> list(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) Long studentId) {
        return Result.success(revenueApplicationService.listRevenueRecords(pageNum, pageSize, studentId));
    }
}
