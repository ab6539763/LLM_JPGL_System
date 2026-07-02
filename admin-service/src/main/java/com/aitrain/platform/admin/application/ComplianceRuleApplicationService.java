package com.aitrain.platform.admin.application;

import com.aitrain.platform.admin.domain.entity.ComplianceRule;
import com.aitrain.platform.admin.infrastructure.mapper.ComplianceRuleMapper;
import com.aitrain.platform.admin.interfaces.dto.ComplianceRuleVO;
import com.aitrain.platform.admin.interfaces.dto.CreateComplianceRuleRequest;
import com.aitrain.platform.admin.interfaces.dto.UpdateComplianceRuleRequest;
import com.aitrain.platform.common.audit.Audited;
import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.tenant.TenantContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ComplianceRuleApplicationService {

    private final ComplianceRuleMapper complianceRuleMapper;

    public List<ComplianceRuleVO> listRules(String ruleType) {
        LambdaQueryWrapper<ComplianceRule> wrapper = new LambdaQueryWrapper<ComplianceRule>()
                .eq(ComplianceRule::getTenantId, TenantContext.getTenantId())
                .eq(ComplianceRule::getDeleted, 0)
                .orderByDesc(ComplianceRule::getCreatedAt);
        if (ruleType != null && !ruleType.isBlank()) {
            wrapper.eq(ComplianceRule::getRuleType, ruleType);
        }
        return complianceRuleMapper.selectList(wrapper).stream().map(this::toVO).collect(Collectors.toList());
    }

    @Transactional
    @Audited(module = "admin", action = "COMPLIANCE_RULE_CREATE", targetType = "ComplianceRule")
    public ComplianceRuleVO create(CreateComplianceRuleRequest request) {
        ComplianceRule rule = new ComplianceRule();
        rule.setTenantId(TenantContext.getTenantId());
        rule.setRuleType(request.getRuleType());
        rule.setRuleContent(request.getRuleContent());
        rule.setEnabled(true);
        complianceRuleMapper.insert(rule);
        return toVO(rule);
    }

    @Transactional
    @Audited(module = "admin", action = "COMPLIANCE_RULE_UPDATE", targetType = "ComplianceRule")
    public ComplianceRuleVO update(Long id, UpdateComplianceRuleRequest request) {
        ComplianceRule rule = complianceRuleMapper.selectById(id);
        if (rule == null) {
            throw new BusinessException(ErrorCode.COMPLIANCE_RULE_NOT_FOUND);
        }
        if (request.getRuleContent() != null) {
            rule.setRuleContent(request.getRuleContent());
        }
        if (request.getEnabled() != null) {
            rule.setEnabled(request.getEnabled());
        }
        complianceRuleMapper.updateById(rule);
        return toVO(rule);
    }

    private ComplianceRuleVO toVO(ComplianceRule rule) {
        ComplianceRuleVO vo = new ComplianceRuleVO();
        BeanUtils.copyProperties(rule, vo);
        return vo;
    }
}
