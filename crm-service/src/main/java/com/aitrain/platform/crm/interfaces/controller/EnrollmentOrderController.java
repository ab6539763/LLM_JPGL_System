package com.aitrain.platform.crm.interfaces.controller;

import com.aitrain.platform.common.core.result.Result;
import com.aitrain.platform.crm.application.EnrollmentApplicationService;
import com.aitrain.platform.crm.interfaces.dto.CreateEnrollmentOrderRequest;
import com.aitrain.platform.crm.interfaces.dto.EnrollmentOrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "CRM-报名成交")
@RestController
@RequestMapping("/api/v1/crm/orders")
@RequiredArgsConstructor
public class EnrollmentOrderController {

    private final EnrollmentApplicationService enrollmentApplicationService;

    @Operation(summary = "创建报名单")
    @PostMapping
    @PreAuthorize("hasAuthority('crm:order:create')")
    public Result<EnrollmentOrderVO> create(@Valid @RequestBody CreateEnrollmentOrderRequest request) {
        return Result.success(enrollmentApplicationService.createOrder(request));
    }

    @Operation(summary = "报名单详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('crm:order:create')")
    public Result<EnrollmentOrderVO> get(@PathVariable Long id) {
        return Result.success(enrollmentApplicationService.getOrder(id));
    }

    @Operation(summary = "确认成交（模拟支付）")
    @PostMapping("/{id}/pay")
    @PreAuthorize("hasAuthority('crm:order:pay')")
    public Result<EnrollmentOrderVO> pay(@PathVariable Long id) {
        return Result.success(enrollmentApplicationService.confirmPayment(id));
    }
}
