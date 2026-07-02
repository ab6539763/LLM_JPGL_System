package com.aitrain.platform.crm.application;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.crm.domain.entity.FollowRecord;
import com.aitrain.platform.crm.domain.entity.Lead;
import com.aitrain.platform.crm.domain.service.ComplianceCheckService;
import com.aitrain.platform.crm.domain.service.LeadDomainService;
import com.aitrain.platform.crm.infrastructure.mapper.FollowRecordMapper;
import com.aitrain.platform.crm.infrastructure.mapper.LeadMapper;
import com.aitrain.platform.crm.interfaces.dto.CreateFollowRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FollowApplicationServiceTest {

    @Mock
    private FollowRecordMapper followRecordMapper;
    @Mock
    private LeadMapper leadMapper;
    @Mock
    private LeadDomainService leadDomainService;
    @Mock
    private ComplianceCheckService complianceCheckService;

    @InjectMocks
    private FollowApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
        TenantContext.setUserId(3001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void addFollowRecord_blocksComplianceViolation() {
        CreateFollowRequest request = new CreateFollowRequest();
        request.setLeadId(1L);
        request.setContent("我们保证就业");

        doThrow(new BusinessException(2001, "内容包含违规信息"))
                .when(complianceCheckService).checkContent("FOLLOW_NOTE", request.getContent());

        assertThatThrownBy(() -> service.addFollowRecord(request))
                .isInstanceOf(BusinessException.class);

        verify(followRecordMapper, never()).insert(any(FollowRecord.class));
    }

    @Test
    void addFollowRecord_leadNotFound() {
        CreateFollowRequest request = new CreateFollowRequest();
        request.setLeadId(99L);
        request.setContent("正常跟进内容");

        when(leadMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> service.addFollowRecord(request))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void addFollowRecord_success() {
        CreateFollowRequest request = new CreateFollowRequest();
        request.setLeadId(1L);
        request.setFollowType("CALL");
        request.setContent("学员对课程很感兴趣");

        Lead lead = new Lead();
        lead.setId(1L);
        lead.setStatus("FOLLOWING");
        when(leadMapper.selectById(1L)).thenReturn(lead);

        service.addFollowRecord(request);

        verify(complianceCheckService).checkContent("FOLLOW_NOTE", request.getContent());
        verify(followRecordMapper).insert(any(FollowRecord.class));
        verify(leadDomainService).markFollowing(lead);
        verify(leadMapper).updateById(lead);
    }
}
