package com.aitrain.platform.finance.application;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefundApplicationServiceTest {

    @Mock
    private RefundRequestMapper refundRequestMapper;
    @Mock
    private RefundPolicyMapper refundPolicyMapper;
    @Mock
    private EscrowAccountMapper escrowAccountMapper;
    @Mock
    private EscrowLedgerMapper escrowLedgerMapper;
    @Spy
    private RefundCalculationEngine calculationEngine = new RefundCalculationEngine(new ObjectMapper());
    @Mock
    private DomainEventPublisher eventPublisher;
    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private RefundApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void calculate_success() {
        mockEscrowAndPolicy();
        when(jdbcTemplate.queryForObject(contains("lesson_consumption"), eq(Integer.class), anyLong())).thenReturn(2);
        when(jdbcTemplate.queryForObject(contains("total_lessons"), eq(Integer.class), anyLong())).thenReturn(48);
        when(jdbcTemplate.queryForObject(contains("enrolled_at"), eq(LocalDateTime.class), anyLong()))
                .thenReturn(LocalDateTime.now().minusDays(30));

        RefundCalculationResult result = service.calculate(new RefundCalculateRequest(10L, 1L));

        assertThat(result.getFinalRefund()).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    void apply_frozenAccount() {
        EscrowAccount account = activeAccount();
        account.setAccountStatus("FROZEN");
        when(escrowAccountMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(account);

        RefundApplyRequest request = new RefundApplyRequest();
        request.setStudentId(10L);
        request.setCourseId(1L);

        assertThatThrownBy(() -> service.apply(request)).isInstanceOf(BusinessException.class);
    }

    @Test
    void apply_zeroRefund() {
        mockEscrowAndPolicy();
        RefundCalculationResult zeroResult = new RefundCalculationResult();
        zeroResult.setFinalRefund(BigDecimal.ZERO);
        doReturn(zeroResult).when(calculationEngine).calculate(any(), any(), anyInt(), anyInt(), any());

        RefundApplyRequest request = new RefundApplyRequest();
        request.setStudentId(10L);
        request.setCourseId(1L);

        assertThatThrownBy(() -> service.apply(request)).isInstanceOf(BusinessException.class);
    }

    @Test
    void apply_success() {
        mockEscrowAndPolicy();
        when(jdbcTemplate.queryForObject(contains("lesson_consumption"), eq(Integer.class), anyLong())).thenReturn(0);
        when(jdbcTemplate.queryForObject(contains("total_lessons"), eq(Integer.class), anyLong())).thenReturn(48);
        when(jdbcTemplate.queryForObject(contains("enrolled_at"), eq(LocalDateTime.class), anyLong()))
                .thenReturn(LocalDateTime.now().minusDays(3));
        when(refundRequestMapper.insert(any(RefundRequest.class))).thenAnswer(inv -> {
            RefundRequest r = inv.getArgument(0);
            r.setId(100L);
            return 1;
        });

        RefundApplyRequest request = new RefundApplyRequest();
        request.setStudentId(10L);
        request.setCourseId(1L);

        RefundRequestVO vo = service.apply(request);

        assertThat(vo.getStatus()).isEqualTo("PENDING");
        verify(escrowAccountMapper).updateById(any(EscrowAccount.class));
        verify(eventPublisher).publish(any());
    }

    @Test
    void approve_notFound() {
        when(refundRequestMapper.selectById(1L)).thenReturn(null);

        assertThatThrownBy(() -> service.approve(1L, new RefundApproveRequest()))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void approve_invalidStatus() {
        RefundRequest refund = pendingRefund();
        refund.setStatus("APPROVED");
        when(refundRequestMapper.selectById(1L)).thenReturn(refund);

        assertThatThrownBy(() -> service.approve(1L, new RefundApproveRequest()))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void approve_success() {
        RefundRequest refund = pendingRefund();
        when(refundRequestMapper.selectById(1L)).thenReturn(refund);

        EscrowAccount account = activeAccount();
        account.setRefundableBalance(new BigDecimal("19800"));
        account.setTotalRefunded(BigDecimal.ZERO);
        when(escrowAccountMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(account);

        RefundApproveRequest request = new RefundApproveRequest();
        request.setApprovedAmount(new BigDecimal("15000"));

        RefundRequestVO vo = service.approve(1L, request);

        assertThat(vo.getStatus()).isEqualTo("APPROVED");
        verify(escrowLedgerMapper).insert(any(EscrowLedger.class));
        verify(eventPublisher).publish(any());
    }

    @Test
    void listRefunds_withStatus() {
        RefundRequest refund = pendingRefund();
        Page<RefundRequest> page = new Page<>(1, 20);
        page.setRecords(List.of(refund));
        page.setTotal(1);
        when(refundRequestMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        var result = service.listRefunds(1, 20, "PENDING");

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getList()).hasSize(1);
    }

    private void mockEscrowAndPolicy() {
        when(escrowAccountMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(activeAccount());
        RefundPolicy policy = new RefundPolicy();
        policy.setId(1L);
        policy.setPolicyType("BY_STAGE");
        policy.setRulesJson("""
                {"coolingOffDays":7,"coolingOffFullRefund":true,"deductionFee":500,
                 "stages":[{"maxLessonPercent":25,"refundRatio":0.75}]}
                """);
        when(refundPolicyMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(policy);
    }

    private EscrowAccount activeAccount() {
        EscrowAccount account = new EscrowAccount();
        account.setId(1L);
        account.setStudentId(10L);
        account.setOrderId(20L);
        account.setAccountStatus("ACTIVE");
        account.setTotalPrepaid(new BigDecimal("19800"));
        account.setTotalRecognized(BigDecimal.ZERO);
        account.setRefundableBalance(new BigDecimal("19800"));
        return account;
    }

    private RefundRequest pendingRefund() {
        RefundRequest refund = new RefundRequest();
        refund.setId(1L);
        refund.setRefundNo("REF20240101001");
        refund.setStudentId(10L);
        refund.setOrderId(20L);
        refund.setCalculatedAmount(new BigDecimal("19800"));
        refund.setStatus("PENDING");
        return refund;
    }
}
