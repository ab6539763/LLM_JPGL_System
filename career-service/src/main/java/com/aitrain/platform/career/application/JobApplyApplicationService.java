package com.aitrain.platform.career.application;

import com.aitrain.platform.career.domain.entity.JobApplication;
import com.aitrain.platform.career.domain.entity.JobPosting;
import com.aitrain.platform.career.infrastructure.mapper.JobApplicationMapper;
import com.aitrain.platform.career.infrastructure.mapper.JobPostingMapper;
import com.aitrain.platform.career.interfaces.dto.ApplyJobRequest;
import com.aitrain.platform.career.interfaces.dto.JobApplicationVO;
import com.aitrain.platform.career.interfaces.dto.UpdateApplicationStatusRequest;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobApplyApplicationService {

    private final JobApplicationMapper jobApplicationMapper;
    private final JobPostingMapper jobPostingMapper;
    private final JdbcTemplate jdbcTemplate;

    @Transactional
    public JobApplicationVO apply(ApplyJobRequest request) {
        assertStudentGraduated(request.getStudentId());

        JobPosting job = jobPostingMapper.selectById(request.getJobId());
        if (job == null || !"OPEN".equals(job.getStatus())) {
            throw new BusinessException(ErrorCode.JOB_NOT_FOUND);
        }

        Long dup = jobApplicationMapper.selectCount(new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getStudentId, request.getStudentId())
                .eq(JobApplication::getJobId, request.getJobId())
                .eq(JobApplication::getDeleted, 0));
        if (dup > 0) {
            throw new BusinessException(ErrorCode.CONFLICT.getCode(), "已投递该岗位");
        }

        JobApplication application = new JobApplication();
        application.setTenantId(TenantContext.getTenantId());
        application.setStudentId(request.getStudentId());
        application.setJobId(request.getJobId());
        application.setStatus("APPLIED");
        application.setAppliedAt(LocalDateTime.now());
        application.setRemark(request.getRemark());
        jobApplicationMapper.insert(application);
        return toVO(application);
    }

    @Transactional
    public JobApplicationVO updateStatus(Long id, UpdateApplicationStatusRequest request) {
        JobApplication application = jobApplicationMapper.selectById(id);
        if (application == null) {
            throw new BusinessException(ErrorCode.JOB_APPLICATION_NOT_FOUND);
        }
        application.setStatus(request.getStatus());
        jobApplicationMapper.updateById(application);
        return toVO(application);
    }

    public List<JobApplicationVO> listByStudent(Long studentId) {
        return jobApplicationMapper.selectList(new LambdaQueryWrapper<JobApplication>()
                        .eq(JobApplication::getTenantId, TenantContext.getTenantId())
                        .eq(JobApplication::getStudentId, studentId)
                        .eq(JobApplication::getDeleted, 0)
                        .orderByDesc(JobApplication::getAppliedAt))
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    private void assertStudentGraduated(Long studentId) {
        try {
            String status = jdbcTemplate.queryForObject(
                    "SELECT enrollment_status FROM student.student WHERE id = ? AND deleted = 0",
                    String.class, studentId);
            if (!"COMPLETED".equals(status)) {
                throw new BusinessException(ErrorCode.STUDENT_NOT_GRADUATED);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.STUDENT_NOT_FOUND);
        }
    }

    private JobApplicationVO toVO(JobApplication application) {
        JobApplicationVO vo = new JobApplicationVO();
        BeanUtils.copyProperties(application, vo);
        return vo;
    }
}
