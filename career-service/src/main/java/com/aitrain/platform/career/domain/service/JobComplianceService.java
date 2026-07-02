package com.aitrain.platform.career.domain.service;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.core.exception.ErrorCode;
import com.aitrain.platform.common.tenant.TenantContext;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class JobComplianceService {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public void checkJobDescription(String content) {
        if (!StringUtils.hasText(content)) {
            return;
        }
        Long tenantId = TenantContext.getTenantId();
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
                            log.warn("岗位描述合规拦截: word={}", word);
                            throw new BusinessException(ErrorCode.COMPLIANCE_BLOCKED.getCode(),
                                    "岗位描述包含违规用语：" + word);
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
}
