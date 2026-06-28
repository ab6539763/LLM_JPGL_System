package com.aitrain.platform.crm.domain.service;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.tenant.TenantContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComplianceCheckServiceTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    private ComplianceCheckService service;

    @BeforeEach
    void setUp() {
        service = new ComplianceCheckService(jdbcTemplate, new ObjectMapper());
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldBlockGuaranteedEmploymentPhrase() {
        when(jdbcTemplate.queryForList(anyString(), eq(1001L))).thenReturn(List.of(
                Map.of("rule_content",
                        "{\"words\":[\"保证就业\",\"包就业\"],\"message\":\"内容包含违规承诺用语\"}")
        ));
        assertThrows(BusinessException.class,
                () -> service.checkContent("FOLLOW_NOTE", "我们保证就业，欢迎报名"));
    }

    @Test
    void shouldPassNormalContent() {
        when(jdbcTemplate.queryForList(anyString(), eq(1001L))).thenReturn(List.of(
                Map.of("rule_content",
                        "{\"words\":[\"保证就业\"],\"message\":\"违规\"}")
        ));
        assertDoesNotThrow(() -> service.checkContent("FOLLOW_NOTE", "学员对课程很感兴趣，已预约试听"));
    }
}
