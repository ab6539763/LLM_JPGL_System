package com.aitrain.platform.bi.application;

import com.aitrain.platform.common.domain.event.integration.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 领域事件 → BI 事件事实表。
 */
@Component
@RequiredArgsConstructor
public class BiEventListener {

    private final EventFactIngestService ingestService;

    @EventListener
    @Transactional
    public void onLeadCreated(LeadCreatedEvent event) {
        ingestService.withTenant(event.getTenantId(), () ->
                ingestService.ingest(event, "LEAD", event.getLeadId(), null,
                        "lead.created:" + event.getLeadId()));
    }

    @EventListener
    @Transactional
    public void onLeadAssigned(LeadAssignedEvent event) {
        ingestService.withTenant(event.getTenantId(), () ->
                ingestService.ingest(event, "LEAD", event.getLeadId(), null,
                        "lead.assigned:" + event.getLeadId() + ":" + event.getId()));
    }

    @EventListener
    @Transactional
    public void onLeadConverted(LeadConvertedEvent event) {
        ingestService.withTenant(event.getTenantId(), () ->
                ingestService.ingest(event, "LEAD", event.getLeadId(), null,
                        "lead.converted:" + event.getLeadId()));
    }

    @EventListener
    @Transactional
    public void onOrderPaid(OrderPaidEvent event) {
        ingestService.withTenant(event.getTenantId(), () ->
                ingestService.ingest(event, "ORDER", event.getOrderId(), event.getAmount(),
                        "order.paid:" + event.getOrderId()));
    }

    @EventListener
    @Transactional
    public void onStudentCreated(StudentCreatedEvent event) {
        ingestService.withTenant(event.getTenantId(), () ->
                ingestService.ingest(event, "STUDENT", event.getStudentId(), null,
                        "student.created:" + event.getStudentId()));
    }

    @EventListener
    @Transactional
    public void onLessonConsumed(LessonConsumedEvent event) {
        ingestService.withTenant(event.getTenantId(), () ->
                ingestService.ingest(event, "LESSON", event.getConsumptionId(), event.getConsumedAmount(),
                        event.getIdempotentKey()));
    }

    @EventListener
    @Transactional
    public void onRevenueRecognized(RevenueRecognizedEvent event) {
        ingestService.withTenant(event.getTenantId(), () ->
                ingestService.ingest(event, "REVENUE", event.getRevenueRecordId(), event.getRecognizedAmount(),
                        event.getIdempotentKey()));
    }

    @EventListener
    @Transactional
    public void onCourseCompleted(CourseCompletedEvent event) {
        ingestService.withTenant(event.getTenantId(), () ->
                ingestService.ingest(event, "COMPLETION", event.getStudentId(), null,
                        "course.completed:" + event.getStudentId() + ":" + event.getClassId()));
    }

    @EventListener
    @Transactional
    public void onEmploymentRecorded(EmploymentRecordedEvent event) {
        if (!Boolean.TRUE.equals(event.getVerified())) {
            return;
        }
        ingestService.withTenant(event.getTenantId(), () ->
                ingestService.ingest(event, "EMPLOYMENT", event.getEmploymentRecordId(), null,
                        "employment.recorded:" + event.getEmploymentRecordId()));
    }

    @EventListener
    @Transactional
    public void onRefundApproved(RefundApprovedEvent event) {
        ingestService.withTenant(event.getTenantId(), () ->
                ingestService.ingest(event, "REFUND", event.getRefundRequestId(), event.getApprovedAmount(),
                        "refund.approved:" + event.getRefundRequestId()));
    }
}
