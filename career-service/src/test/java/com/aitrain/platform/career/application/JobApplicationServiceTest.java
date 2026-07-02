package com.aitrain.platform.career.application;

import com.aitrain.platform.career.domain.entity.JobPosting;
import com.aitrain.platform.career.domain.service.JobComplianceService;
import com.aitrain.platform.career.infrastructure.mapper.JobPostingMapper;
import com.aitrain.platform.career.interfaces.dto.CreateJobRequest;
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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    @Mock
    private JobPostingMapper jobPostingMapper;
    @Mock
    private JobComplianceService jobComplianceService;

    @InjectMocks
    private JobApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void listJobs_filtersByStatus() {
        JobPosting job = new JobPosting();
        job.setJobTitle("AI工程师");
        when(jobPostingMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(job));

        assertThat(service.listJobs("OPEN")).hasSize(1);
    }

    @Test
    void create_checksCompliance() {
        when(jobPostingMapper.insert(any(JobPosting.class))).thenAnswer(inv -> {
            JobPosting j = inv.getArgument(0);
            j.setId(1L);
            return 1;
        });

        CreateJobRequest request = new CreateJobRequest();
        request.setCompanyId(10L);
        request.setJobTitle("AI工程师");
        request.setJobDescription("负责模型训练");

        assertThat(service.create(request).getJobTitle()).isEqualTo("AI工程师");
        verify(jobComplianceService).checkJobDescription("负责模型训练");
    }

    @Test
    void getJob_notFound() {
        when(jobPostingMapper.selectById(99L)).thenReturn(null);
        assertThatThrownBy(() -> service.getJob(99L))
                .isInstanceOf(BusinessException.class);
    }
}
