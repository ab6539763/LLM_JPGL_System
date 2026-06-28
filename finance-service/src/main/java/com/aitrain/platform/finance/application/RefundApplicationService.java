package com.aitrain.platform.finance.application;

import cn.hutool.core.util.IdUtil;
import com.aitrain.platform.common.audit.Audited;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.domain.event.integration.RefundAppliedEvent;
import com.aitrain.platform.common.domain.event.integration.RefundApprovedEvent;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.finance.domain.entity.EscrowAccount;
import com.aitrain.platform.finance.domain.entity.EscrowLedger;
import com.aitrain.platform.finance.domain.entity.RefundPolicy;
import com.aitrain.platform.finance.domain.entity.RefundRequest;
import com.aitrain.platform.finance.domain.service.RefundCalculationEngine;
import com.aitrain.platform.finance.infrastructure.mapper.EscrowAccountMapper;
import com.aitrain.platform.finance.infrastructure.mapper.EscrowLedgerMapper;
import com.aitrain.platform.finance.infrastructure.mapper.RefundPolicyMapper;
import com.aitrain.platform.finance.infrastructure.mapper.RefundRequestMapper;
import com.aitrain.platform.finance.interfaces.dto.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefundApplicationService {

    private final RefundRequestMapper refundRequestMapper;
    private final RefundPolicyMapper refundPolicyMapper;
    private final EscrowAccountMapper escrowAccountMapper;
    private final EscrowLedgerMapper escrowLedgerMapper;
    private final RefundCalculationEngine calculationEngine;
    private final DomainEventPublisher eventPublisher;
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public RefundCalculationResult calculate(RefundCalculateRequest request) {
        EscrowAccount account = loadEscrowAccount(request.getStudentId());
        RefundPolicy policy = loadPolicy(request.getCourseId());
        LessonProgress progress = loadLessonProgress(request.getStudentId());
        LocalDateTime enrolledAt = loadEnrolledAt(request.getStudentId());
        return calculationEngine.calculate(policy, account,
                progress.consumedLessons(), progress.totalLessons(), enrolledAt);
    }

    @Transactional
    @Audited(module = "finance", action = "REFUND_APPLY", targetType = "RefundRequest")
    public RefundRequestVO apply(RefundApplyRequest request) {
        EscrowAccount account = loadEscrowAccount(request.getStudentId());
        if (account.getAccountStatus().equals("FROZEN")) {
            throw new BusinessException(ErrorCode.REFUND_REQUEST_INVALID.getCode(), "资金账户已冻结");
        }

        RefundCalculationResult calc = calculate(new RefundCalculateRequest(
                request.getStudentId(), request.getCourseId()));
        if (calc.getFinalRefund().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.REFUND_REQUEST_INVALID.getCode(), "可退金额为零");
        }

        RefundRequest refund = new RefundRequest();
        refund.setTenantId(TenantContext.getTenantId());
        refund.setRefundNo(generateRefundNo());
        refund.setStudentId(request.getStudentId());
        refund.setOrderId(account.getOrderId());
        refund.setApplyAmount(request.getApplyAmount() != null ? request.getApplyAmount() : calc.getFinalRefund());
        refund.setCalculatedAmount(calc.getFinalRefund());
        try {
            refund.setCalculationDetail(objectMapper.writeValueAsString(calc));
        } catch (Exception e) {
            refund.setCalculationDetail("{}");
        }
        refund.setStatus("PENDING");
        refund.setAppliedAt(LocalDateTime.now());
        refundRequestMapper.insert(refund);

        account.setAccountStatus("FROZEN");
        escrowAccountMapper.updateById(account);

        RefundAppliedEvent appliedEvent = new RefundAppliedEvent();
        appliedEvent.setRefundRequestId(refund.getId());
        appliedEvent.setRefundNo(refund.getRefundNo());
        appliedEvent.setStudentId(refund.getStudentId());
        appliedEvent.setOrderId(refund.getOrderId());
        appliedEvent.setCalculatedAmount(refund.getCalculatedAmount());
        eventPublisher.publish(appliedEvent);

        return toVO(refund);
    }

    @Transactional
    @Audited(module = "finance", action = "REFUND_APPROVE", targetType = "RefundRequest")
    public RefundRequestVO approve(Long id, RefundApproveRequest request) {
        RefundRequest refund = refundRequestMapper.selectById(id);
        if (refund == null) {
            throw new BusinessException(ErrorCode.REFUND_REQUEST_NOT_FOUND);
        }
        if (!"PENDING".equals(refund.getStatus())) {
            throw new BusinessException(ErrorCode.REFUND_REQUEST_INVALID);
        }

        BigDecimal approvedAmount = request.getApprovedAmount() != null
                ? request.getApprovedAmount() : refund.getCalculatedAmount();

        EscrowAccount account = loadEscrowAccount(refund.getStudentId());
        if (approvedAmount.compareTo(account.getRefundableBalance()) > 0) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_REFUNDABLE_BALANCE);
        }

        account.setTotalRefunded(account.getTotalRefunded().add(approvedAmount));
        account.setRefundableBalance(account.getRefundableBalance().subtract(approvedAmount));
        account.setAccountStatus("CLOSED");
        escrowAccountMapper.updateById(account);

        EscrowLedger ledger = new EscrowLedger();
        ledger.setTenantId(TenantContext.getTenantId());
        ledger.setAccountId(account.getId());
        ledger.setEntryType("REFUND");
        ledger.setAmount(approvedAmount.negate());
        ledger.setBalanceAfter(account.getRefundableBalance());
        ledger.setRefType("REFUND_REQUEST");
        ledger.setRefId(refund.getId());
        ledger.setRemark("退费出账");
        escrowLedgerMapper.insert(ledger);

        refund.setApprovedAmount(approvedAmount);
        refund.setStatus("APPROVED");
        refund.setApprovedAt(LocalDateTime.now());
        refundRequestMapper.updateById(refund);

        RefundApprovedEvent event = new RefundApprovedEvent();
        event.setRefundRequestId(refund.getId());
        event.setRefundNo(refund.getRefundNo());
        event.setStudentId(refund.getStudentId());
        event.setOrderId(refund.getOrderId());
        event.setApprovedAmount(approvedAmount);
        eventPublisher.publish(event);

        log.info("退费 {} 审批通过，金额 {}", refund.getRefundNo(), approvedAmount);
        return toVO(refund);
    }

    public PageResult<RefundRequestVO> listRefunds(long pageNum, long pageSize, String status) {
        LambdaQueryWrapper<RefundRequest> wrapper = new LambdaQueryWrapper<RefundRequest>()
                .eq(RefundRequest::getTenantId, TenantContext.getTenantId())
                .eq(RefundRequest::getDeleted, 0)
                .orderByDesc(RefundRequest::getAppliedAt);
        if (status != null && !status.isBlank()) {
            wrapper.eq(RefundRequest::getStatus, status);
        }
        Page<RefundRequest> page = refundRequestMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        List<RefundRequestVO> list = page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(list, page.getTotal(), pageNum, pageSize);
    }

    private EscrowAccount loadEscrowAccount(Long studentId) {
        EscrowAccount account = escrowAccountMapper.selectOne(new LambdaQueryWrapper<EscrowAccount>()
                .eq(EscrowAccount::getTenantId, TenantContext.getTenantId())
                .eq(EscrowAccount::getStudentId, studentId)
                .eq(EscrowAccount::getDeleted, 0)
                .last("LIMIT 1"));
        if (account == null) {
            throw new BusinessException(ErrorCode.ESCROW_ACCOUNT_NOT_FOUND);
        }
        return account;
    }

    private RefundPolicy loadPolicy(Long courseId) {
        LambdaQueryWrapper<RefundPolicy> wrapper = new LambdaQueryWrapper<RefundPolicy>()
                .eq(RefundPolicy::getTenantId, TenantContext.getTenantId())
                .eq(RefundPolicy::getStatus, 1)
                .eq(RefundPolicy::getDeleted, 0)
                .orderByDesc(RefundPolicy::getEffectiveFrom);
        if (courseId != null) {
            wrapper.and(w -> w.eq(RefundPolicy::getCourseId, courseId).or().isNull(RefundPolicy::getCourseId));
        }
        RefundPolicy policy = refundPolicyMapper.selectOne(wrapper.last("LIMIT 1"));
        if (policy == null) {
            throw new BusinessException(ErrorCode.REFUND_POLICY_NOT_FOUND);
        }
        return policy;
    }

    private LessonProgress loadLessonProgress(Long studentId) {
        try {
            Integer consumed = jdbcTemplate.queryForObject("""
                    SELECT COUNT(*) FROM lms.lesson_consumption
                    WHERE student_id = ? AND deleted = 0
                    """, Integer.class, studentId);
            Integer total = jdbcTemplate.queryForObject("""
                    SELECT c.total_lessons FROM student.student s
                    JOIN lms.course c ON s.course_id = c.id
                    WHERE s.id = ? AND s.deleted = 0
                    """, Integer.class, studentId);
            return new LessonProgress(consumed != null ? consumed : 0, total != null ? total : 0);
        } catch (Exception e) {
            return new LessonProgress(0, 0);
        }
    }

    private LocalDateTime loadEnrolledAt(Long studentId) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT enrolled_at FROM student.student WHERE id = ? AND deleted = 0",
                    LocalDateTime.class, studentId);
        } catch (Exception e) {
            return null;
        }
    }

    private String generateRefundNo() {
        return "REF" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + IdUtil.fastSimpleUUID().substring(0, 6).toUpperCase();
    }

    private RefundRequestVO toVO(RefundRequest refund) {
        RefundRequestVO vo = new RefundRequestVO();
        BeanUtils.copyProperties(refund, vo);
        return vo;
    }

    private record LessonProgress(int consumedLessons, int totalLessons) {}
}
