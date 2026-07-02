package com.aitrain.platform.crm.application;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.domain.event.DomainEventPublisher;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.crm.domain.entity.Lead;
import com.aitrain.platform.crm.domain.entity.Opportunity;
import com.aitrain.platform.crm.domain.service.ComplianceCheckService;
import com.aitrain.platform.crm.domain.service.LeadDomainService;
import com.aitrain.platform.crm.infrastructure.mapper.CustomerMapper;
import com.aitrain.platform.crm.infrastructure.mapper.LeadMapper;
import com.aitrain.platform.crm.infrastructure.mapper.OpportunityMapper;
import com.aitrain.platform.crm.interfaces.dto.ConvertLeadRequest;
import com.aitrain.platform.crm.interfaces.dto.UpdateOpportunityStageRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OpportunityApplicationServiceTest {

    @Mock
    private LeadMapper leadMapper;
    @Mock
    private CustomerMapper customerMapper;
    @Mock
    private OpportunityMapper opportunityMapper;
    @Mock
    private LeadDomainService leadDomainService;
    @Mock
    private ComplianceCheckService complianceCheckService;
    @Mock
    private DomainEventPublisher eventPublisher;

    @InjectMocks
    private OpportunityApplicationService service;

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
    void convertLead_success() {
        Lead lead = new Lead();
        lead.setId(1L);
        lead.setName("张三");
        lead.setMobile("13900001111");
        lead.setStatus("FOLLOWING");
        when(leadMapper.selectById(1L)).thenReturn(lead);
        when(complianceCheckService.getStageWinProbability(any())).thenReturn(10);
        when(customerMapper.insert(any(com.aitrain.platform.crm.domain.entity.Customer.class))).thenAnswer(inv -> {
            var c = inv.getArgument(0, com.aitrain.platform.crm.domain.entity.Customer.class);
            c.setId(10L);
            return 1;
        });
        when(opportunityMapper.insert(any(Opportunity.class))).thenAnswer(inv -> {
            Opportunity o = inv.getArgument(0);
            o.setId(20L);
            return 1;
        });

        ConvertLeadRequest request = new ConvertLeadRequest();
        request.setLeadId(1L);
        request.setExpectedAmount(new BigDecimal("19800"));
        request.setCourseName("大模型课程");

        var vo = service.convertLead(request);

        assertThat(vo.getId()).isEqualTo(20L);
        verify(eventPublisher).publish(any());
    }

    @Test
    void convertLead_alreadyConverted() {
        Lead lead = new Lead();
        lead.setId(1L);
        lead.setStatus("CONVERTED");
        when(leadMapper.selectById(1L)).thenReturn(lead);

        ConvertLeadRequest request = new ConvertLeadRequest();
        request.setLeadId(1L);
        assertThatThrownBy(() -> service.convertLead(request))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void listOpportunities_returnsPage() {
        Opportunity opp = new Opportunity();
        opp.setId(1L);
        Page<Opportunity> page = new Page<>(1, 20);
        page.setRecords(List.of(opp));
        page.setTotal(1);
        when(opportunityMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        assertThat(service.listOpportunities(1, 20, null).getTotal()).isEqualTo(1);
    }

    @Test
    void updateStage_success() {
        Opportunity opp = new Opportunity();
        opp.setId(5L);
        when(opportunityMapper.selectById(5L)).thenReturn(opp);
        when(complianceCheckService.getStageWinProbability(any())).thenReturn(50);

        UpdateOpportunityStageRequest request = new UpdateOpportunityStageRequest();
        request.setOpportunityId(5L);
        request.setStage("S2");

        var vo = service.updateStage(request);
        assertThat(vo.getStage()).isEqualTo("S2");
    }
}
