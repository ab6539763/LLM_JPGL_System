package com.aitrain.platform.bi.application;

import com.aitrain.platform.common.domain.event.integration.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BiEventListenerTest {

    @Mock
    private EventFactIngestService ingestService;

    @InjectMocks
    private BiEventListener listener;

    @Test
    void onLeadCreated() {
        LeadCreatedEvent event = new LeadCreatedEvent();
        event.setTenantId(1001L);
        event.setLeadId(10L);

        listener.onLeadCreated(event);

        verify(ingestService).withTenant(eq(1001L), any(Runnable.class));
    }

    @Test
    void onLeadAssigned() {
        LeadAssignedEvent event = new LeadAssignedEvent();
        event.setTenantId(1001L);
        event.setLeadId(10L);
        event.setId("evt-1");

        listener.onLeadAssigned(event);

        verify(ingestService).withTenant(eq(1001L), any(Runnable.class));
    }

    @Test
    void onOrderPaid() {
        OrderPaidEvent event = new OrderPaidEvent();
        event.setTenantId(1001L);
        event.setOrderId(20L);
        event.setAmount(new BigDecimal("19800"));

        listener.onOrderPaid(event);

        verify(ingestService).withTenant(eq(1001L), any(Runnable.class));
    }

    @Test
    void onStudentCreated() {
        StudentCreatedEvent event = new StudentCreatedEvent();
        event.setTenantId(1001L);
        event.setStudentId(30L);

        listener.onStudentCreated(event);

        verify(ingestService).withTenant(eq(1001L), any(Runnable.class));
    }

    @Test
    void onLessonConsumed() {
        LessonConsumedEvent event = new LessonConsumedEvent();
        event.setTenantId(1001L);
        event.setConsumptionId(40L);
        event.setConsumedAmount(new BigDecimal("412.50"));
        event.setIdempotentKey("lesson:40");

        listener.onLessonConsumed(event);

        verify(ingestService).withTenant(eq(1001L), any(Runnable.class));
    }

    @Test
    void onEmploymentRecorded_skipsUnverified() {
        EmploymentRecordedEvent event = new EmploymentRecordedEvent();
        event.setTenantId(1001L);
        event.setEmploymentRecordId(50L);
        event.setVerified(false);

        listener.onEmploymentRecorded(event);

        verify(ingestService, never()).withTenant(anyLong(), any());
    }

    @Test
    void onEmploymentRecorded_verified() {
        EmploymentRecordedEvent event = new EmploymentRecordedEvent();
        event.setTenantId(1001L);
        event.setEmploymentRecordId(50L);
        event.setVerified(true);

        listener.onEmploymentRecorded(event);

        verify(ingestService).withTenant(eq(1001L), any(Runnable.class));
    }

    @Test
    void onRefundApproved() {
        RefundApprovedEvent event = new RefundApprovedEvent();
        event.setTenantId(1001L);
        event.setRefundRequestId(60L);
        event.setApprovedAmount(new BigDecimal("15000"));

        listener.onRefundApproved(event);

        verify(ingestService).withTenant(eq(1001L), any(Runnable.class));
    }
}
