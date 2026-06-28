package com.aitrain.platform.student.application;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.domain.event.integration.OrderPaidEvent;
import com.aitrain.platform.common.domain.event.integration.StudentCreatedEvent;
import com.aitrain.platform.student.domain.entity.ClassEnrollment;
import com.aitrain.platform.student.domain.entity.Student;
import com.aitrain.platform.student.infrastructure.mapper.ClassEnrollmentMapper;
import com.aitrain.platform.student.infrastructure.mapper.StudentMapper;
import com.aitrain.platform.student.interfaces.dto.EnrollClassRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentApplicationServiceTest {

    @Mock
    private StudentMapper studentMapper;
    @Mock
    private ClassEnrollmentMapper classEnrollmentMapper;
    @Mock
    private DomainEventPublisher eventPublisher;
    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private StudentApplicationService service;

    @Test
    void createFromOrder_createsStudent() {
        OrderPaidEvent event = new OrderPaidEvent();
        event.setTenantId(1L);
        event.setOrderId(10L);
        event.setCustomerId(20L);
        event.setAmount(new BigDecimal("19800"));

        when(studentMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(jdbcTemplate.queryForMap(anyString(), eq(20L))).thenReturn(Map.of("name", "张三", "mobile", "13800138000"));
        when(studentMapper.insert(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            s.setId(100L);
            return 1;
        });

        service.createFromOrder(event);

        verify(studentMapper).insert(any(Student.class));
        verify(eventPublisher).publish(any(StudentCreatedEvent.class));
    }

    @Test
    void createFromOrder_idempotentByOrderId() {
        OrderPaidEvent event = new OrderPaidEvent();
        event.setTenantId(1L);
        event.setOrderId(10L);

        when(studentMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        service.createFromOrder(event);

        verify(studentMapper, never()).insert(any(Student.class));
        verify(eventPublisher, never()).publish(any());
    }

    @Test
    void enrollClass_rejectsWhenFull() {
        Student student = new Student();
        student.setId(1L);
        when(studentMapper.selectById(1L)).thenReturn(student);
        when(jdbcTemplate.queryForMap(anyString(), eq(10L), any()))
                .thenReturn(Map.of("class_name", "春季班", "max_students", 30, "current_students", 30, "status", "OPEN"));

        EnrollClassRequest request = new EnrollClassRequest();
        request.setStudentId(1L);
        request.setClassId(10L);

        assertThatThrownBy(() -> service.enrollClass(request))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void enrollClass_success() {
        Student student = new Student();
        student.setId(1L);
        when(studentMapper.selectById(1L)).thenReturn(student);
        when(jdbcTemplate.queryForMap(anyString(), eq(10L), any()))
                .thenReturn(Map.of("class_name", "春季班", "max_students", 30, "current_students", 5, "status", "OPEN"));
        when(classEnrollmentMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        EnrollClassRequest request = new EnrollClassRequest();
        request.setStudentId(1L);
        request.setClassId(10L);

        service.enrollClass(request);

        verify(classEnrollmentMapper).insert(any(ClassEnrollment.class));
        verify(eventPublisher).publish(any());
    }
}
