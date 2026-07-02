package com.aitrain.platform.finance.application;

import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.domain.event.integration.LessonConsumedEvent;
import com.aitrain.platform.common.domain.event.integration.RevenueRecognizedEvent;
import com.aitrain.platform.finance.domain.entity.EscrowAccount;
import com.aitrain.platform.finance.domain.entity.EscrowLedger;
import com.aitrain.platform.finance.domain.entity.RevenueRecord;
import com.aitrain.platform.finance.infrastructure.mapper.EscrowAccountMapper;
import com.aitrain.platform.finance.infrastructure.mapper.EscrowLedgerMapper;
import com.aitrain.platform.finance.infrastructure.mapper.RevenueRecordMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RevenueApplicationServiceTest {

    @Mock
    private RevenueRecordMapper revenueRecordMapper;
    @Mock
    private EscrowAccountMapper escrowAccountMapper;
    @Mock
    private EscrowLedgerMapper escrowLedgerMapper;
    @Mock
    private DomainEventPublisher eventPublisher;
    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private RevenueApplicationService service;

    @Test
    void recognizeRevenue_idempotent() {
        LessonConsumedEvent event = new LessonConsumedEvent();
        event.setTenantId(1L);
        event.setIdempotentKey("1:10:1");
        event.setConsumptionId(100L);
        event.setStudentId(1L);
        event.setConsumedAmount(new BigDecimal("412.50"));

        when(revenueRecordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        service.recognizeRevenue(event);

        verify(escrowAccountMapper, never()).updateById(any(EscrowAccount.class));
        verify(eventPublisher, never()).publish(any());
    }

    @Test
    void recognizeRevenue_success() {
        LessonConsumedEvent event = new LessonConsumedEvent();
        event.setTenantId(1L);
        event.setIdempotentKey("1:10:1");
        event.setConsumptionId(100L);
        event.setStudentId(1L);
        event.setConsumedAmount(new BigDecimal("412.50"));

        when(revenueRecordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        EscrowAccount account = new EscrowAccount();
        account.setId(50L);
        account.setTotalRecognized(BigDecimal.ZERO);
        account.setRefundableBalance(new BigDecimal("19800"));
        when(escrowAccountMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(account);
        when(escrowAccountMapper.updateById(any(EscrowAccount.class))).thenReturn(1);
        when(revenueRecordMapper.insert(any(RevenueRecord.class))).thenAnswer(inv -> {
            RevenueRecord r = inv.getArgument(0);
            r.setId(200L);
            return 1;
        });

        service.recognizeRevenue(event);

        verify(escrowLedgerMapper).insert(any(EscrowLedger.class));
        verify(eventPublisher).publish(any(RevenueRecognizedEvent.class));
        verify(jdbcTemplate).update(anyString(), eq(100L), eq(1L));
    }
}
