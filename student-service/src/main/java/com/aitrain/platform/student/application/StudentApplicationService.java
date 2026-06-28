package com.aitrain.platform.student.application;

import cn.hutool.core.util.IdUtil;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.core.result.PageResult;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.domain.event.integration.ClassAssignedEvent;
import com.aitrain.platform.common.domain.event.integration.CourseCompletedEvent;
import com.aitrain.platform.common.domain.event.integration.OrderPaidEvent;
import com.aitrain.platform.common.domain.event.integration.RefundApprovedEvent;
import com.aitrain.platform.common.domain.event.integration.StudentCreatedEvent;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.student.domain.entity.ClassEnrollment;
import com.aitrain.platform.student.domain.entity.Student;
import com.aitrain.platform.student.domain.enums.EnrollmentStatus;
import com.aitrain.platform.student.infrastructure.mapper.ClassEnrollmentMapper;
import com.aitrain.platform.student.infrastructure.mapper.StudentMapper;
import com.aitrain.platform.student.interfaces.dto.EnrollClassRequest;
import com.aitrain.platform.student.interfaces.dto.StudentVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentApplicationService {

    private final StudentMapper studentMapper;
    private final ClassEnrollmentMapper classEnrollmentMapper;
    private final DomainEventPublisher eventPublisher;
    private final JdbcTemplate jdbcTemplate;

    @EventListener
    @Transactional
    public void onOrderPaid(OrderPaidEvent event) {
        TenantContext.setTenantId(event.getTenantId());
        try {
            createFromOrder(event);
        } finally {
            TenantContext.clear();
        }
    }

    @EventListener
    @Transactional
    public void onRefundApproved(RefundApprovedEvent event) {
        TenantContext.setTenantId(event.getTenantId());
        try {
            Student student = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                    .eq(Student::getTenantId, event.getTenantId())
                    .eq(Student::getOrderId, event.getOrderId())
                    .eq(Student::getDeleted, 0)
                    .last("LIMIT 1"));
            if (student != null) {
                student.setEnrollmentStatus(EnrollmentStatus.REFUNDED.name());
                studentMapper.updateById(student);
                log.info("学员 {} 退费完成，学籍状态更新为 REFUNDED", student.getStudentNo());
            }
        } finally {
            TenantContext.clear();
        }
    }

    @EventListener
    @Transactional
    public void onCourseCompleted(CourseCompletedEvent event) {
        TenantContext.setTenantId(event.getTenantId());
        try {
            Student student = studentMapper.selectById(event.getStudentId());
            if (student != null && !EnrollmentStatus.COMPLETED.name().equals(student.getEnrollmentStatus())) {
                student.setEnrollmentStatus(EnrollmentStatus.COMPLETED.name());
                student.setCompletedAt(LocalDateTime.now());
                studentMapper.updateById(student);
                log.info("学员 {} 课程结业", student.getStudentNo());
            }
        } finally {
            TenantContext.clear();
        }
    }

    @Transactional
    public StudentVO createFromOrder(OrderPaidEvent event) {
        Long tenantId = event.getTenantId() != null ? event.getTenantId() : TenantContext.getTenantId();
        TenantContext.setTenantId(tenantId);

        Long exists = studentMapper.selectCount(new LambdaQueryWrapper<Student>()
                .eq(Student::getTenantId, tenantId)
                .eq(Student::getOrderId, event.getOrderId())
                .eq(Student::getDeleted, 0));
        if (exists > 0) {
            log.warn("订单 {} 已创建学员，跳过", event.getOrderId());
            return null;
        }

        Map<String, Object> customerInfo = loadCustomerInfo(event.getOrderId(), event.getCustomerId());

        Student student = new Student();
        student.setTenantId(tenantId);
        student.setStudentNo(generateStudentNo());
        student.setOrderId(event.getOrderId());
        student.setLeadId(event.getLeadId());
        student.setCustomerId(event.getCustomerId());
        student.setName((String) customerInfo.getOrDefault("name", "未知"));
        student.setMobile((String) customerInfo.getOrDefault("mobile", ""));
        student.setCourseId(event.getCourseId());
        student.setCourseName(event.getCourseName());
        student.setOrderAmount(event.getAmount());
        student.setEnrollmentStatus(EnrollmentStatus.ENROLLED.name());
        student.setEnrolledAt(LocalDateTime.now());
        studentMapper.insert(student);

        StudentCreatedEvent createdEvent = new StudentCreatedEvent();
        createdEvent.setTenantId(tenantId);
        createdEvent.setStudentId(student.getId());
        createdEvent.setStudentNo(student.getStudentNo());
        createdEvent.setOrderId(event.getOrderId());
        createdEvent.setLeadId(event.getLeadId());
        createdEvent.setName(student.getName());
        eventPublisher.publish(createdEvent);

        log.info("订单 {} 自动创建学员 {}", event.getOrderNo(), student.getStudentNo());
        return toVO(student);
    }

    public PageResult<StudentVO> listStudents(long pageNum, long pageSize, String status, String keyword) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<Student>()
                .eq(Student::getTenantId, TenantContext.getTenantId())
                .eq(Student::getDeleted, 0)
                .orderByDesc(Student::getCreatedAt);
        if (status != null && !status.isBlank()) {
            wrapper.eq(Student::getEnrollmentStatus, status);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Student::getName, keyword)
                    .or().like(Student::getStudentNo, keyword)
                    .or().like(Student::getMobile, keyword));
        }
        Page<Student> page = studentMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        List<StudentVO> list = page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(list, page.getTotal(), pageNum, pageSize);
    }

    public StudentVO getStudent(Long id) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new BusinessException(ErrorCode.STUDENT_NOT_FOUND);
        }
        return toVO(student);
    }

    @Transactional
    public StudentVO enrollClass(EnrollClassRequest request) {
        Student student = studentMapper.selectById(request.getStudentId());
        if (student == null) {
            throw new BusinessException(ErrorCode.STUDENT_NOT_FOUND);
        }

        Map<String, Object> classInfo = jdbcTemplate.queryForMap("""
                SELECT class_name, max_students, current_students, status
                FROM lms.training_class WHERE id = ? AND tenant_id = ? AND deleted = 0
                """, request.getClassId(), TenantContext.getTenantId());

        int max = ((Number) classInfo.get("max_students")).intValue();
        int current = ((Number) classInfo.get("current_students")).intValue();
        if (current >= max) {
            throw new BusinessException(ErrorCode.CLASS_FULL);
        }

        Long enrolled = classEnrollmentMapper.selectCount(new LambdaQueryWrapper<ClassEnrollment>()
                .eq(ClassEnrollment::getStudentId, request.getStudentId())
                .eq(ClassEnrollment::getClassId, request.getClassId())
                .eq(ClassEnrollment::getDeleted, 0));
        if (enrolled > 0) {
            throw new BusinessException(ErrorCode.CONFLICT.getCode(), "学员已在该班级");
        }

        ClassEnrollment enrollment = new ClassEnrollment();
        enrollment.setTenantId(TenantContext.getTenantId());
        enrollment.setStudentId(request.getStudentId());
        enrollment.setClassId(request.getClassId());
        enrollment.setEnrollStatus("ACTIVE");
        enrollment.setJoinedAt(LocalDateTime.now());
        classEnrollmentMapper.insert(enrollment);

        student.setEnrollmentStatus(EnrollmentStatus.STUDYING.name());
        studentMapper.updateById(student);

        jdbcTemplate.update("""
                UPDATE lms.training_class SET current_students = current_students + 1, updated_at = NOW()
                WHERE id = ? AND tenant_id = ?
                """, request.getClassId(), TenantContext.getTenantId());

        ClassAssignedEvent event = new ClassAssignedEvent();
        event.setStudentId(student.getId());
        event.setClassId(request.getClassId());
        event.setClassName((String) classInfo.get("class_name"));
        eventPublisher.publish(event);

        return toVO(student);
    }

    private Map<String, Object> loadCustomerInfo(Long orderId, Long customerId) {
        try {
            if (customerId != null) {
                return jdbcTemplate.queryForMap(
                        "SELECT name, mobile FROM crm.customer WHERE id = ? AND deleted = 0", customerId);
            }
            return jdbcTemplate.queryForMap("""
                    SELECT c.name, c.mobile FROM crm.enrollment_order o
                    JOIN crm.customer c ON o.customer_id = c.id
                    WHERE o.id = ? AND o.deleted = 0
                    """, orderId);
        } catch (Exception e) {
            return Map.of("name", "学员", "mobile", "");
        }
    }

    private String generateStudentNo() {
        return "STU" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + IdUtil.fastSimpleUUID().substring(0, 4).toUpperCase();
    }

    private StudentVO toVO(Student student) {
        StudentVO vo = new StudentVO();
        BeanUtils.copyProperties(student, vo);
        return vo;
    }
}
