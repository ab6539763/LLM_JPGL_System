package com.aitrain.platform.finance.application;

import com.aitrain.platform.common.domain.event.integration.OrderPaidEvent;
import com.aitrain.platform.finance.domain.entity.EscrowAccount;
import com.aitrain.platform.finance.domain.entity.EscrowLedger;
import com.aitrain.platform.finance.domain.entity.PaymentOrder;
import com.aitrain.platform.finance.infrastructure.mapper.EscrowAccountMapper;
import com.aitrain.platform.finance.infrastructure.mapper.EscrowLedgerMapper;
import com.aitrain.platform.finance.infrastructure.mapper.PaymentOrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentApplicationServiceTest {

    @Mock
    private PaymentOrderMapper paymentOrderMapper;
    @Mock
    private EscrowAccountMapper escrowAccountMapper;
    @Mock
    private EscrowLedgerMapper escrowLedgerMapper;

    @InjectMocks
    private PaymentApplicationService service;

    @Test
    void openEscrowOnPayment_createsAccount() {
        when(paymentOrderMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(escrowAccountMapper.insert(any(EscrowAccount.class))).thenAnswer(inv -> {
            EscrowAccount a = inv.getArgument(0);
            a.setId(1L);
            return 1;
        });

        OrderPaidEvent event = new OrderPaidEvent();
        event.setTenantId(1001L);
        event.setOrderId(10L);
        event.setOrderNo("ORD001");
        event.setAmount(new BigDecimal("19800"));

        service.openEscrowOnPayment(event);

        verify(paymentOrderMapper).insert(any(PaymentOrder.class));
        verify(escrowAccountMapper).insert(any(EscrowAccount.class));
        verify(escrowLedgerMapper).insert(any(EscrowLedger.class));
    }

    @Test
    void openEscrowOnPayment_idempotent() {
        when(paymentOrderMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        OrderPaidEvent event = new OrderPaidEvent();
        event.setTenantId(1001L);
        event.setOrderId(10L);

        service.openEscrowOnPayment(event);

        verify(paymentOrderMapper, never()).insert(any(PaymentOrder.class));
    }
}
