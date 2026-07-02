package com.aitrain.platform.admin.application;

import com.aitrain.platform.admin.domain.entity.ComplianceRule;
import com.aitrain.platform.admin.infrastructure.mapper.ComplianceRuleMapper;
import com.aitrain.platform.admin.interfaces.dto.CreateComplianceRuleRequest;
import com.aitrain.platform.admin.interfaces.dto.UpdateComplianceRuleRequest;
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
class ComplianceRuleApplicationServiceTest {

    @Mock
    private ComplianceRuleMapper complianceRuleMapper;

    @InjectMocks
    private ComplianceRuleApplicationService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void create_insertsRule() {
        when(complianceRuleMapper.insert(any(ComplianceRule.class))).thenAnswer(inv -> {
            ComplianceRule rule = inv.getArgument(0);
            rule.setId(1L);
            return 1;
        });

        CreateComplianceRuleRequest request = new CreateComplianceRuleRequest();
        request.setRuleType("CONTENT");
        request.setRuleContent("{\"words\":[\"保证就业\"]}");

        var vo = service.create(request);

        assertThat(vo.getRuleType()).isEqualTo("CONTENT");
        verify(complianceRuleMapper).insert(any(ComplianceRule.class));
    }

    @Test
    void update_notFound() {
        when(complianceRuleMapper.selectById(99L)).thenReturn(null);
        assertThatThrownBy(() -> service.update(99L, new UpdateComplianceRuleRequest()))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void listRules_filtersByType() {
        ComplianceRule rule = new ComplianceRule();
        rule.setRuleType("CONTENT");
        when(complianceRuleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(rule));

        assertThat(service.listRules("CONTENT")).hasSize(1);
    }
}
