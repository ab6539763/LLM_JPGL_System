package com.aitrain.platform.notification.application;

import com.aitrain.platform.common.domain.event.integration.*;
import com.aitrain.platform.common.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 领域事件 → 站内信/待办 闭环。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationApplicationService notificationService;
    private final TodoApplicationService todoService;

    private static final Long DEFAULT_ADMIN_ID = 4001L;

    @EventListener
    @Transactional
    public void onOrderPaid(OrderPaidEvent event) {
        withTenant(event.getTenantId(), () ->
                notificationService.sendInApp(DEFAULT_ADMIN_ID,
                        "新订单成交",
                        "订单 " + event.getOrderNo() + " 已支付，金额 ¥" + event.getAmount(),
                        "ORDER_PAID", event.getOrderId()));
    }

    @EventListener
    @Transactional
    public void onStudentCreated(StudentCreatedEvent event) {
        withTenant(event.getTenantId(), () ->
                notificationService.sendInApp(DEFAULT_ADMIN_ID,
                        "新学员建档",
                        "学员 " + event.getName() + "（" + event.getStudentNo() + "）已自动建档",
                        "STUDENT_CREATED", event.getStudentId()));
    }

    @EventListener
    @Transactional
    public void onClassAssigned(ClassAssignedEvent event) {
        withTenant(event.getTenantId(), () ->
                notificationService.sendInApp(DEFAULT_ADMIN_ID,
                        "学员分班",
                        "学员 ID " + event.getStudentId() + " 已分入班级「" + event.getClassName() + "」",
                        "CLASS_ASSIGNED", event.getClassId()));
    }

    @EventListener
    @Transactional
    public void onLeadAssigned(LeadAssignedEvent event) {
        withTenant(event.getTenantId(), () -> {
            notificationService.sendInApp(event.getOwnerId(),
                    "新线索分配",
                    "线索 #" + event.getLeadId() + " 已分配给您，请及时跟进",
                    "LEAD_ASSIGNED", event.getLeadId());
            LocalDateTime dueAt = LocalDateTime.now().plusDays(2);
            todoService.createTodo(event.getOwnerId(), "FOLLOW_REMIND",
                    "跟进线索 #" + event.getLeadId(), "LEAD", event.getLeadId(), dueAt);
        });
    }

    @EventListener
    @Transactional
    public void onRefundApplied(RefundAppliedEvent event) {
        withTenant(event.getTenantId(), () ->
                todoService.createTodo(DEFAULT_ADMIN_ID, "REFUND_APPROVAL",
                        "退费审批：" + event.getRefundNo() + "，金额 ¥" + event.getCalculatedAmount(),
                        "REFUND_REQUEST", event.getRefundRequestId(),
                        LocalDateTime.now().plusDays(1)));
    }

    @EventListener
    @Transactional
    public void onRefundApproved(RefundApprovedEvent event) {
        withTenant(event.getTenantId(), () ->
                notificationService.sendInApp(DEFAULT_ADMIN_ID,
                        "退费已完成",
                        "退费单 " + event.getRefundNo() + " 已审批通过，金额 ¥" + event.getApprovedAmount(),
                        "REFUND_APPROVED", event.getRefundRequestId()));
    }

    @EventListener
    @Transactional
    public void onCourseCompleted(CourseCompletedEvent event) {
        withTenant(event.getTenantId(), () ->
                notificationService.sendInApp(DEFAULT_ADMIN_ID,
                        "学员结业",
                        "学员 ID " + event.getStudentId() + " 已完成课程「" + event.getCourseName() + "」，可进入就业服务",
                        "COURSE_COMPLETED", event.getStudentId()));
    }

    @EventListener
    @Transactional
    public void onEmploymentRecorded(EmploymentRecordedEvent event) {
        withTenant(event.getTenantId(), () ->
                notificationService.sendInApp(DEFAULT_ADMIN_ID,
                        "就业登记核实",
                        "学员 ID " + event.getStudentId() + " 已核实就业：" + event.getCompanyName() + " - " + event.getPosition(),
                        "EMPLOYMENT_RECORDED", event.getEmploymentRecordId()));
    }

    @EventListener
    @Transactional
    public void onRevenueRecognized(RevenueRecognizedEvent event) {
        withTenant(event.getTenantId(), () ->
                log.debug("收入确认通知: student={}, amount={}", event.getStudentId(), event.getRecognizedAmount()));
    }

    private void withTenant(Long tenantId, Runnable action) {
        TenantContext.setTenantId(tenantId);
        try {
            action.run();
        } finally {
            TenantContext.clear();
        }
    }
}
