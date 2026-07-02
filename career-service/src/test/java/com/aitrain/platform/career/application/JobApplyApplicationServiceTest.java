package com.aitrain.platform.career.application;

import com.aitrain.platform.career.domain.entity.JobApplication;
import com.aitrain.platform.career.domain.entity.JobPosting;
import com.aitrain.platform.career.infrastructure.mapper.JobApplicationMapper;
import com.aitrain.platform.career.infrastructure.mapper.JobPostingMapper;
import com.aitrain.platform.career.interfaces.dto.ApplyJobRequest;
import com.aitrain.platform.career.interfaces.dto.UpdateApplicationStatusRequest;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobApplyApplicationServiceTest {

    @Mock
    private JobApplicationMapper jobApplicationMapper;
    @Mock
    private JobPostingMapper jobPostingMapper;
    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private JobApplyApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void apply_success() {
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq(100L))).thenReturn("COMPLETED");
        JobPosting job = new JobPosting();
        job.setId(1L);
        job.setStatus("OPEN");
        when(jobPostingMapper.selectById(1L)).thenReturn(job);
        when(jobApplicationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(jobApplicationMapper.insert(any(JobApplication.class))).thenAnswer(inv -> {
            JobApplication a = inv.getArgument(0);
            a.setId(10L);
            return 1;
        });

        ApplyJobRequest request = new ApplyJobRequest();
        request.setStudentId(100L);
        request.setJobId(1L);

        assertThat(service.apply(request).getId()).isEqualTo(10L);
    }

    @Test
    void apply_studentNotGraduated() {
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq(100L))).thenReturn("STUDYING");

        ApplyJobRequest request = new ApplyJobRequest();
        request.setStudentId(100L);
        request.setJobId(1L);

        assertThatThrownBy(() -> service.apply(request))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void listByStudent_returnsApplications() {
        JobApplication app = new JobApplication();
        app.setId(1L);
        when(jobApplicationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(app));

        assertThat(service.listByStudent(100L)).hasSize(1);
    }

    @Test
    void updateStatus_success() {
        JobApplication app = new JobApplication();
        app.setId(1L);
        when(jobApplicationMapper.selectById(1L)).thenReturn(app);

        UpdateApplicationStatusRequest request = new UpdateApplicationStatusRequest();
        request.setStatus("INTERVIEW");

        assertThat(service.updateStatus(1L, request).getStatus()).isEqualTo("INTERVIEW");
    }
}
