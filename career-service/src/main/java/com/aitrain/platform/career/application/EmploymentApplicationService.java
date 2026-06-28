package com.aitrain.platform.career.application;

import com.aitrain.platform.common.audit.Audited;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.domain.event.integration.EmploymentRecordedEvent;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.career.domain.entity.EmploymentRecord;
import com.aitrain.platform.career.infrastructure.mapper.EmploymentRecordMapper;
import com.aitrain.platform.career.interfaces.dto.CreateEmploymentRecordRequest;
import com.aitrain.platform.career.interfaces.dto.EmploymentRecordVO;
import com.aitrain.platform.career.interfaces.dto.VerifyEmploymentRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmploymentApplicationService {

    private final EmploymentRecordMapper employmentRecordMapper;
    private final DomainEventPublisher eventPublisher;

    @Transactional
    public EmploymentRecordVO create(CreateEmploymentRecordRequest request) {
        EmploymentRecord record = new EmploymentRecord();
        record.setTenantId(TenantContext.getTenantId());
        record.setStudentId(request.getStudentId());
        record.setCompanyName(request.getCompanyName());
        record.setPosition(request.getPosition());
        record.setEmploymentType(request.getEmploymentType() != null ? request.getEmploymentType() : "FULL_TIME");
        record.setEmployedAt(request.getEmployedAt());
        record.setVerified(false);
        employmentRecordMapper.insert(record);
        return toVO(record);
    }

    @Transactional
    @Audited(module = "career", action = "EMPLOYMENT_VERIFY", targetType = "EmploymentRecord")
    public EmploymentRecordVO verify(Long id, VerifyEmploymentRequest request) {
        EmploymentRecord record = employmentRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(ErrorCode.EMPLOYMENT_RECORD_NOT_FOUND);
        }
        record.setVerified(true);
        record.setVerificationMethod(request.getVerificationMethod());
        employmentRecordMapper.updateById(record);

        EmploymentRecordedEvent event = new EmploymentRecordedEvent();
        event.setEmploymentRecordId(record.getId());
        event.setStudentId(record.getStudentId());
        event.setCompanyName(record.getCompanyName());
        event.setPosition(record.getPosition());
        event.setEmploymentType(record.getEmploymentType());
        event.setVerified(true);
        eventPublisher.publish(event);

        return toVO(record);
    }

    public List<EmploymentRecordVO> listByStudent(Long studentId) {
        return employmentRecordMapper.selectList(new LambdaQueryWrapper<EmploymentRecord>()
                        .eq(EmploymentRecord::getTenantId, TenantContext.getTenantId())
                        .eq(EmploymentRecord::getStudentId, studentId)
                        .eq(EmploymentRecord::getDeleted, 0)
                        .orderByDesc(EmploymentRecord::getEmployedAt))
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    private EmploymentRecordVO toVO(EmploymentRecord record) {
        EmploymentRecordVO vo = new EmploymentRecordVO();
        BeanUtils.copyProperties(record, vo);
        return vo;
    }
}
