package com.aitrain.platform.career.application;

import com.aitrain.platform.career.domain.entity.JobPosting;
import com.aitrain.platform.career.domain.service.JobComplianceService;
import com.aitrain.platform.career.infrastructure.mapper.JobPostingMapper;
import com.aitrain.platform.career.interfaces.dto.CreateJobRequest;
import com.aitrain.platform.career.interfaces.dto.JobPostingVO;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobApplicationService {

    private final JobPostingMapper jobPostingMapper;
    private final JobComplianceService jobComplianceService;

    public List<JobPostingVO> listJobs(String status) {
        LambdaQueryWrapper<JobPosting> wrapper = new LambdaQueryWrapper<JobPosting>()
                .eq(JobPosting::getTenantId, TenantContext.getTenantId())
                .eq(JobPosting::getDeleted, 0)
                .orderByDesc(JobPosting::getPublishedAt);
        if (status != null && !status.isBlank()) {
            wrapper.eq(JobPosting::getStatus, status);
        }
        return jobPostingMapper.selectList(wrapper).stream().map(this::toVO).collect(Collectors.toList());
    }

    @Transactional
    public JobPostingVO create(CreateJobRequest request) {
        jobComplianceService.checkJobDescription(request.getJobDescription());

        JobPosting job = new JobPosting();
        job.setTenantId(TenantContext.getTenantId());
        job.setCompanyId(request.getCompanyId());
        job.setJobTitle(request.getJobTitle());
        job.setJobDescription(request.getJobDescription());
        job.setLocation(request.getLocation());
        job.setEmploymentType(request.getEmploymentType() != null ? request.getEmploymentType() : "FULL_TIME");
        job.setStatus("OPEN");
        job.setPublishedAt(LocalDateTime.now());
        jobPostingMapper.insert(job);
        return toVO(job);
    }

    public JobPostingVO getJob(Long id) {
        JobPosting job = jobPostingMapper.selectById(id);
        if (job == null) {
            throw new BusinessException(ErrorCode.JOB_NOT_FOUND);
        }
        return toVO(job);
    }

    private JobPostingVO toVO(JobPosting job) {
        JobPostingVO vo = new JobPostingVO();
        BeanUtils.copyProperties(job, vo);
        return vo;
    }
}
