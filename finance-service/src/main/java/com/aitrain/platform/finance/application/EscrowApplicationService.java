package com.aitrain.platform.finance.application;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.finance.domain.entity.EscrowAccount;
import com.aitrain.platform.finance.domain.entity.EscrowLedger;
import com.aitrain.platform.finance.infrastructure.mapper.EscrowAccountMapper;
import com.aitrain.platform.finance.infrastructure.mapper.EscrowLedgerMapper;
import com.aitrain.platform.finance.interfaces.dto.EscrowAccountVO;
import com.aitrain.platform.finance.interfaces.dto.EscrowLedgerVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EscrowApplicationService {

    private final EscrowAccountMapper escrowAccountMapper;
    private final EscrowLedgerMapper escrowLedgerMapper;

    public EscrowAccountVO getByStudentId(Long studentId) {
        EscrowAccount account = escrowAccountMapper.selectOne(new LambdaQueryWrapper<EscrowAccount>()
                .eq(EscrowAccount::getTenantId, TenantContext.getTenantId())
                .eq(EscrowAccount::getStudentId, studentId)
                .eq(EscrowAccount::getDeleted, 0)
                .last("LIMIT 1"));
        if (account == null) {
            throw new BusinessException(ErrorCode.ESCROW_ACCOUNT_NOT_FOUND);
        }
        EscrowAccountVO vo = new EscrowAccountVO();
        BeanUtils.copyProperties(account, vo);
        return vo;
    }

    public List<EscrowLedgerVO> listLedger(Long studentId) {
        EscrowAccount account = escrowAccountMapper.selectOne(new LambdaQueryWrapper<EscrowAccount>()
                .eq(EscrowAccount::getTenantId, TenantContext.getTenantId())
                .eq(EscrowAccount::getStudentId, studentId)
                .eq(EscrowAccount::getDeleted, 0)
                .last("LIMIT 1"));
        if (account == null) {
            throw new BusinessException(ErrorCode.ESCROW_ACCOUNT_NOT_FOUND);
        }
        return escrowLedgerMapper.selectList(new LambdaQueryWrapper<EscrowLedger>()
                        .eq(EscrowLedger::getTenantId, TenantContext.getTenantId())
                        .eq(EscrowLedger::getAccountId, account.getId())
                        .eq(EscrowLedger::getDeleted, 0)
                        .orderByAsc(EscrowLedger::getCreatedAt))
                .stream().map(ledger -> {
                    EscrowLedgerVO vo = new EscrowLedgerVO();
                    BeanUtils.copyProperties(ledger, vo);
                    return vo;
                }).collect(Collectors.toList());
    }
}
