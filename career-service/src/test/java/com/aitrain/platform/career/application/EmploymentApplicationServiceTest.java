package com.aitrain.platform.career.application;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.career.domain.entity.EmploymentRecord;
import com.aitrain.platform.career.infrastructure.mapper.EmploymentRecordMapper;
import com.aitrain.platform.career.interfaces.dto.CreateEmploymentRecordRequest;
import com.aitrain.platform.career.interfaces.dto.VerifyEmploymentRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmploymentApplicationServiceTest {

    @Mock
    private EmploymentRecordMapper employmentRecordMapper;
    @Mock
    private DomainEventPublisher eventPublisher;

    @InjectMocks
    private EmploymentApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void create_insertsRecord() {
        when(employmentRecordMapper.insert(any(EmploymentRecord.class))).thenAnswer(inv -> {
            EmploymentRecord r = inv.getArgument(0);
            r.setId(1L);
            return 1;
        });

        CreateEmploymentRecordRequest request = new CreateEmploymentRecordRequest();
        request.setStudentId(100L);
        request.setCompanyName("科技公司");
        request.setPosition("AI工程师");
        request.setEmployedAt(LocalDate.now());

        var vo = service.create(request);
        assertThat(vo.getCompanyName()).isEqualTo("科技公司");
    }

    @Test
    void verify_notFound() {
        when(employmentRecordMapper.selectById(99L)).thenReturn(null);
        assertThatThrownBy(() -> service.verify(99L, new VerifyEmploymentRequest()))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void verify_publishesEvent() {
        EmploymentRecord record = new EmploymentRecord();
        record.setId(1L);
        record.setStudentId(100L);
        record.setCompanyName("科技公司");
        record.setPosition("AI工程师");
        record.setEmploymentType("FULL_TIME");
        when(employmentRecordMapper.selectById(1L)).thenReturn(record);

        VerifyEmploymentRequest request = new VerifyEmploymentRequest();
        request.setVerificationMethod("PHONE");

        service.verify(1L, request);

        verify(eventPublisher).publish(any());
        assertThat(record.getVerified()).isTrue();
    }

    @Test
    void listByStudent_returnsRecords() {
        EmploymentRecord record = new EmploymentRecord();
        record.setId(1L);
        when(employmentRecordMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(record));

        assertThat(service.listByStudent(100L)).hasSize(1);
    }
}
