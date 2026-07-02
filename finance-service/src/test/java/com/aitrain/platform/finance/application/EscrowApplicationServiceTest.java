package com.aitrain.platform.finance.application;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.finance.domain.entity.EscrowAccount;
import com.aitrain.platform.finance.domain.entity.EscrowLedger;
import com.aitrain.platform.finance.infrastructure.mapper.EscrowAccountMapper;
import com.aitrain.platform.finance.infrastructure.mapper.EscrowLedgerMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EscrowApplicationServiceTest {

    @Mock
    private EscrowAccountMapper escrowAccountMapper;
    @Mock
    private EscrowLedgerMapper escrowLedgerMapper;

    @InjectMocks
    private EscrowApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void getByStudentId_notFound() {
        when(escrowAccountMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        assertThatThrownBy(() -> service.getByStudentId(99L))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void getByStudentId_success() {
        EscrowAccount account = new EscrowAccount();
        account.setId(1L);
        account.setStudentId(10L);
        when(escrowAccountMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(account);

        assertThat(service.getByStudentId(10L).getStudentId()).isEqualTo(10L);
    }

    @Test
    void listLedger_returnsEntries() {
        EscrowAccount account = new EscrowAccount();
        account.setId(1L);
        when(escrowAccountMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(account);

        EscrowLedger ledger = new EscrowLedger();
        ledger.setId(1L);
        when(escrowLedgerMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(ledger));

        assertThat(service.listLedger(10L)).hasSize(1);
    }
}
