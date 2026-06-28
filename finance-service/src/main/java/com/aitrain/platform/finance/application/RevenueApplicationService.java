package com.aitrain.platform.finance.application;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.domain.event.integration.LessonConsumedEvent;
import com.aitrain.platform.common.domain.event.integration.RevenueRecognizedEvent;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.finance.domain.entity.EscrowAccount;
import com.aitrain.platform.finance.domain.entity.EscrowLedger;
import com.aitrain.platform.finance.domain.entity.RevenueRecord;
import com.aitrain.platform.finance.infrastructure.mapper.EscrowAccountMapper;
import com.aitrain.platform.finance.infrastructure.mapper.EscrowLedgerMapper;
import com.aitrain.platform.finance.infrastructure.mapper.RevenueRecordMapper;
import com.aitrain.platform.finance.interfaces.dto.RevenueRecordVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RevenueApplicationService {

    private final RevenueRecordMapper revenueRecordMapper;
    private final EscrowAccountMapper escrowAccountMapper;
    private final EscrowLedgerMapper escrowLedgerMapper;
    private final DomainEventPublisher eventPublisher;
    private final JdbcTemplate jdbcTemplate;

    @EventListener
    @Transactional
    public void onLessonConsumed(LessonConsumedEvent event) {
        TenantContext.setTenantId(event.getTenantId());
        try {
            recognizeRevenue(event);
        } finally {
            TenantContext.clear();
        }
    }

    @Transactional
    public RevenueRecordVO recognizeRevenue(LessonConsumedEvent event) {
        Long tenantId = event.getTenantId();
        Long dup = revenueRecordMapper.selectCount(new LambdaQueryWrapper<RevenueRecord>()
                .eq(RevenueRecord::getTenantId, tenantId)
                .eq(RevenueRecord::getIdempotentKey, event.getIdempotentKey())
                .eq(RevenueRecord::getDeleted, 0));
        if (dup > 0) {
            log.warn("课消 {} 已确认收入，跳过", event.getIdempotentKey());
            return null;
        }

        EscrowAccount account = escrowAccountMapper.selectOne(new LambdaQueryWrapper<EscrowAccount>()
                .eq(EscrowAccount::getTenantId, tenantId)
                .eq(EscrowAccount::getStudentId, event.getStudentId())
                .eq(EscrowAccount::getDeleted, 0)
                .last("LIMIT 1"));
        if (account == null) {
            throw new BusinessException(ErrorCode.ESCROW_ACCOUNT_NOT_FOUND);
        }

        BigDecimal amount = event.getConsumedAmount();
        if (amount.compareTo(account.getRefundableBalance()) > 0) {
            amount = account.getRefundableBalance();
        }

        account.setTotalRecognized(account.getTotalRecognized().add(amount));
        account.setRefundableBalance(account.getRefundableBalance().subtract(amount));
        int updated = escrowAccountMapper.updateById(account);
        if (updated == 0) {
            throw new BusinessException(ErrorCode.CONFLICT.getCode(), "资金账户并发更新失败，请重试");
        }

        EscrowLedger ledger = new EscrowLedger();
        ledger.setTenantId(tenantId);
        ledger.setAccountId(account.getId());
        ledger.setEntryType("RECOGNIZED");
        ledger.setAmount(amount.negate());
        ledger.setBalanceAfter(account.getRefundableBalance());
        ledger.setRefType("LESSON_CONSUMPTION");
        ledger.setRefId(event.getConsumptionId());
        ledger.setRemark("课消收入确认");
        escrowLedgerMapper.insert(ledger);

        String period = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        RevenueRecord record = new RevenueRecord();
        record.setTenantId(tenantId);
        record.setConsumptionId(event.getConsumptionId());
        record.setStudentId(event.getStudentId());
        record.setRecognizedAmount(amount);
        record.setRecognizedAt(LocalDateTime.now());
        record.setAccountingPeriod(period);
        record.setIdempotentKey(event.getIdempotentKey());
        revenueRecordMapper.insert(record);

        jdbcTemplate.update("""
                UPDATE lms.lesson_consumption SET finance_synced = TRUE, updated_at = NOW()
                WHERE id = ? AND tenant_id = ?
                """, event.getConsumptionId(), tenantId);

        RevenueRecognizedEvent recognizedEvent = new RevenueRecognizedEvent();
        recognizedEvent.setRevenueRecordId(record.getId());
        recognizedEvent.setConsumptionId(event.getConsumptionId());
        recognizedEvent.setStudentId(event.getStudentId());
        recognizedEvent.setRecognizedAmount(amount);
        recognizedEvent.setAccountingPeriod(period);
        recognizedEvent.setIdempotentKey(event.getIdempotentKey());
        eventPublisher.publish(recognizedEvent);

        log.info("课消 {} 确认收入 {}", event.getIdempotentKey(), amount);
        return toVO(record);
    }

    public PageResult<RevenueRecordVO> listRevenueRecords(long pageNum, long pageSize, Long studentId) {
        LambdaQueryWrapper<RevenueRecord> wrapper = new LambdaQueryWrapper<RevenueRecord>()
                .eq(RevenueRecord::getTenantId, TenantContext.getTenantId())
                .eq(RevenueRecord::getDeleted, 0)
                .orderByDesc(RevenueRecord::getRecognizedAt);
        if (studentId != null) {
            wrapper.eq(RevenueRecord::getStudentId, studentId);
        }
        Page<RevenueRecord> page = revenueRecordMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        List<RevenueRecordVO> list = page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(list, page.getTotal(), pageNum, pageSize);
    }

    private RevenueRecordVO toVO(RevenueRecord record) {
        RevenueRecordVO vo = new RevenueRecordVO();
        BeanUtils.copyProperties(record, vo);
        return vo;
    }
}
