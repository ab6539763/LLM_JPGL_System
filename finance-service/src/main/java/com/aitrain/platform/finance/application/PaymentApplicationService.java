package com.aitrain.platform.finance.application;

import cn.hutool.core.util.IdUtil;
import com.aitrain.platform.common.domain.event.integration.OrderPaidEvent;
import com.aitrain.platform.common.domain.event.integration.StudentCreatedEvent;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.finance.domain.entity.EscrowAccount;
import com.aitrain.platform.finance.domain.entity.EscrowLedger;
import com.aitrain.platform.finance.domain.entity.PaymentOrder;
import com.aitrain.platform.finance.infrastructure.mapper.EscrowAccountMapper;
import com.aitrain.platform.finance.infrastructure.mapper.EscrowLedgerMapper;
import com.aitrain.platform.finance.infrastructure.mapper.PaymentOrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentApplicationService {

    private final PaymentOrderMapper paymentOrderMapper;
    private final EscrowAccountMapper escrowAccountMapper;
    private final EscrowLedgerMapper escrowLedgerMapper;

    @EventListener
    @Transactional
    public void onOrderPaid(OrderPaidEvent event) {
        TenantContext.setTenantId(event.getTenantId());
        try {
            openEscrowOnPayment(event);
        } finally {
            TenantContext.clear();
        }
    }

    @EventListener
    @Transactional
    public void onStudentCreated(StudentCreatedEvent event) {
        TenantContext.setTenantId(event.getTenantId());
        try {
            linkStudentToEscrow(event);
        } finally {
            TenantContext.clear();
        }
    }

    @Transactional
    public void openEscrowOnPayment(OrderPaidEvent event) {
        Long tenantId = event.getTenantId();
        Long exists = paymentOrderMapper.selectCount(new LambdaQueryWrapper<PaymentOrder>()
                .eq(PaymentOrder::getTenantId, tenantId)
                .eq(PaymentOrder::getEnrollmentOrderId, event.getOrderId())
                .eq(PaymentOrder::getDeleted, 0));
        if (exists > 0) {
            log.warn("订单 {} 已创建支付单，跳过", event.getOrderId());
            return;
        }

        PaymentOrder payment = new PaymentOrder();
        payment.setTenantId(tenantId);
        payment.setPaymentNo(generatePaymentNo());
        payment.setEnrollmentOrderId(event.getOrderId());
        payment.setAmount(event.getAmount());
        payment.setPayMethod("OFFLINE");
        payment.setPayStatus("SUCCESS");
        payment.setPaidAt(LocalDateTime.now());
        paymentOrderMapper.insert(payment);

        EscrowAccount account = new EscrowAccount();
        account.setTenantId(tenantId);
        account.setOrderId(event.getOrderId());
        account.setTotalPrepaid(event.getAmount());
        account.setTotalRecognized(java.math.BigDecimal.ZERO);
        account.setTotalRefunded(java.math.BigDecimal.ZERO);
        account.setRefundableBalance(event.getAmount());
        account.setAccountStatus("ACTIVE");
        escrowAccountMapper.insert(account);

        EscrowLedger ledger = new EscrowLedger();
        ledger.setTenantId(tenantId);
        ledger.setAccountId(account.getId());
        ledger.setEntryType("PREPAID");
        ledger.setAmount(event.getAmount());
        ledger.setBalanceAfter(event.getAmount());
        ledger.setRefType("ENROLLMENT_ORDER");
        ledger.setRefId(event.getOrderId());
        ledger.setRemark("报名收款入账");
        escrowLedgerMapper.insert(ledger);

        log.info("订单 {} 开立资金账户，预收 {}", event.getOrderNo(), event.getAmount());
    }

    private void linkStudentToEscrow(StudentCreatedEvent event) {
        escrowAccountMapper.update(null, new LambdaUpdateWrapper<EscrowAccount>()
                .eq(EscrowAccount::getTenantId, event.getTenantId())
                .eq(EscrowAccount::getOrderId, event.getOrderId())
                .isNull(EscrowAccount::getStudentId)
                .set(EscrowAccount::getStudentId, event.getStudentId()));

        paymentOrderMapper.update(null, new LambdaUpdateWrapper<PaymentOrder>()
                .eq(PaymentOrder::getTenantId, event.getTenantId())
                .eq(PaymentOrder::getEnrollmentOrderId, event.getOrderId())
                .isNull(PaymentOrder::getStudentId)
                .set(PaymentOrder::getStudentId, event.getStudentId()));
    }

    private String generatePaymentNo() {
        return "PAY" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + IdUtil.fastSimpleUUID().substring(0, 6).toUpperCase();
    }
}
