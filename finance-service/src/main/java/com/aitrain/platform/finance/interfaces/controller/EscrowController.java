package com.aitrain.platform.finance.interfaces.controller;

import com.aitrain.platform.common.core.result.Result;
import com.aitrain.platform.finance.application.EscrowApplicationService;
import com.aitrain.platform.finance.interfaces.dto.EscrowAccountVO;
import com.aitrain.platform.finance.interfaces.dto.EscrowLedgerVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "资金账户")
@RestController
@RequestMapping("/api/v1/finance/escrow")
@RequiredArgsConstructor
public class EscrowController {

    private final EscrowApplicationService escrowApplicationService;

    @Operation(summary = "查询学员资金账户")
    @GetMapping("/accounts/{studentId}")
    @PreAuthorize("hasAuthority('finance:escrow:view')")
    public Result<EscrowAccountVO> getAccount(@PathVariable Long studentId) {
        return Result.success(escrowApplicationService.getByStudentId(studentId));
    }

    @Operation(summary = "查询资金流水")
    @GetMapping("/accounts/{studentId}/ledger")
    @PreAuthorize("hasAuthority('finance:escrow:view')")
    public Result<List<EscrowLedgerVO>> listLedger(@PathVariable Long studentId) {
        return Result.success(escrowApplicationService.listLedger(studentId));
    }
}
