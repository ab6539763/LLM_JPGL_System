package com.aitrain.platform.finance.interfaces.controller;

import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.core.result.Result;
import com.aitrain.platform.finance.application.RefundApplicationService;
import com.aitrain.platform.finance.interfaces.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "退费管理")
@RestController
@RequestMapping("/api/v1/finance/refunds")
@RequiredArgsConstructor
public class RefundController {

    private final RefundApplicationService refundApplicationService;

    @Operation(summary = "退费试算")
    @PostMapping("/calculate")
    @PreAuthorize("hasAuthority('finance:refund:calculate')")
    public Result<RefundCalculationResult> calculate(@Valid @RequestBody RefundCalculateRequest request) {
        return Result.success(refundApplicationService.calculate(request));
    }

    @Operation(summary = "提交退费申请")
    @PostMapping
    @PreAuthorize("hasAuthority('finance:refund:apply')")
    public Result<RefundRequestVO> apply(@Valid @RequestBody RefundApplyRequest request) {
        return Result.success(refundApplicationService.apply(request));
    }

    @Operation(summary = "审批退费")
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('finance:refund:approve')")
    public Result<RefundRequestVO> approve(@PathVariable Long id,
                                         @RequestBody(required = false) RefundApproveRequest request) {
        return Result.success(refundApplicationService.approve(id,
                request != null ? request : new RefundApproveRequest()));
    }

    @Operation(summary = "退费申请列表")
    @GetMapping
    @PreAuthorize("hasAuthority('finance:refund:apply')")
    public Result<PageResult<RefundRequestVO>> list(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) String status) {
        return Result.success(refundApplicationService.listRefunds(pageNum, pageSize, status));
    }
}
