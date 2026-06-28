package com.aitrain.platform.crm.domain.service;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.tenant.TenantContext;
import com.aitrain.platform.crm.domain.enums.OpportunityStage;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 合规校验服务：敏感词拦截（读取 admin.compliance_rule）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ComplianceCheckService {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public void checkContent(String contentType, String content) {
        if (!StringUtils.hasText(content)) {
            return;
        }
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            return;
        }
        List<Map<String, Object>> rules = jdbcTemplate.queryForList("""
                SELECT CAST(rule_content AS VARCHAR) AS rule_content FROM admin.compliance_rule
                WHERE tenant_id = ? AND rule_type = 'SENSITIVE_WORD' AND enabled = TRUE AND deleted = 0
                """, tenantId);

        for (Map<String, Object> row : rules) {
            try {
                JsonNode rule = objectMapper.readTree(row.get("rule_content").toString());
                JsonNode words = rule.get("words");
                if (words != null && words.isArray()) {
                    for (Iterator<JsonNode> it = words.elements(); it.hasNext(); ) {
                        String word = it.next().asText();
                        if (content.contains(word)) {
                            String message = rule.has("message")
                                    ? rule.get("message").asText()
                                    : ErrorCode.COMPLIANCE_BLOCKED.getMessage();
                            log.warn("合规拦截: type={}, word={}, content={}", contentType, word, content);
                            throw new BusinessException(ErrorCode.COMPLIANCE_BLOCKED.getCode(), message);
                        }
                    }
                }
            } catch (BusinessException ex) {
                throw ex;
            } catch (Exception ex) {
                log.error("合规规则解析失败", ex);
            }
        }
    }

    public int getStageWinProbability(OpportunityStage stage) {
        return switch (stage) {
            case S1 -> 10;
            case S2 -> 30;
            case S3 -> 50;
            case S4 -> 70;
            case S5 -> 90;
        };
    }
}
