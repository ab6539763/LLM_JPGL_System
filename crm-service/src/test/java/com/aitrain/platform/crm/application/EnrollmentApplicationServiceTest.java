package com.aitrain.platform.crm.application;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.crm.domain.entity.EnrollmentOrder;
import com.aitrain.platform.crm.domain.entity.Opportunity;
import com.aitrain.platform.crm.infrastructure.mapper.EnrollmentOrderMapper;
import com.aitrain.platform.crm.infrastructure.mapper.OpportunityMapper;
import com.aitrain.platform.crm.interfaces.dto.CreateEnrollmentOrderRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentApplicationServiceTest {

    @Mock
    private OpportunityMapper opportunityMapper;
    @Mock
    private EnrollmentOrderMapper enrollmentOrderMapper;
    @Mock
    private DomainEventPublisher eventPublisher;

    @InjectMocks
    private EnrollmentApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void createOrder_success() {
        Opportunity opp = new Opportunity();
        opp.setId(1L);
        opp.setCustomerId(10L);
        opp.setLeadId(5L);
        opp.setCourseId(100L);
        opp.setCourseName("大模型课程");
        when(opportunityMapper.selectById(1L)).thenReturn(opp);
        when(enrollmentOrderMapper.insert(any(EnrollmentOrder.class))).thenAnswer(inv -> {
            EnrollmentOrder o = inv.getArgument(0);
            o.setId(20L);
            return 1;
        });

        CreateEnrollmentOrderRequest request = new CreateEnrollmentOrderRequest();
        request.setOpportunityId(1L);
        request.setOriginalPrice(new BigDecimal("19800"));

        var vo = service.createOrder(request);
        assertThat(vo.getId()).isEqualTo(20L);
        verify(opportunityMapper).updateById(opp);
    }

    @Test
    void createOrder_negativePayable() {
        Opportunity opp = new Opportunity();
        opp.setId(1L);
        when(opportunityMapper.selectById(1L)).thenReturn(opp);

        CreateEnrollmentOrderRequest request = new CreateEnrollmentOrderRequest();
        request.setOpportunityId(1L);
        request.setOriginalPrice(new BigDecimal("1000"));
        request.setDiscountAmount(new BigDecimal("2000"));

        assertThatThrownBy(() -> service.createOrder(request))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void confirmPayment_publishesEvent() {
        EnrollmentOrder order = new EnrollmentOrder();
        order.setId(20L);
        order.setStatus("PENDING_PAY");
        order.setPayableAmount(new BigDecimal("19800"));
        when(enrollmentOrderMapper.selectById(20L)).thenReturn(order);

        service.confirmPayment(20L);

        verify(eventPublisher).publish(any());
        verify(enrollmentOrderMapper).updateById(order);
    }
}
