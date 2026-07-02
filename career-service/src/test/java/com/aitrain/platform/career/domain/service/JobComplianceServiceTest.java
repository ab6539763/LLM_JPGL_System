package com.aitrain.platform.career.domain.service;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.common.tenant.TenantContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobComplianceServiceTest {

    @Mock
    private JdbcTemplate jdbcTemplate;
    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private JobComplianceService service;

    @BeforeEach
    void setUp() {
        TenantContext.setTenantId(1001L);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void checkJobDescription_emptyContent() {
        assertThatCode(() -> service.checkJobDescription(null)).doesNotThrowAnyException();
        assertThatCode(() -> service.checkJobDescription("  ")).doesNotThrowAnyException();
    }

    @Test
    void checkJobDescription_clean() {
        when(jdbcTemplate.queryForList(anyString(), any(Object.class)))
                .thenReturn(List.of(Map.of("rule_content", "{\"words\":[\"保证就业\"]}")));

        assertThatCode(() -> service.checkJobDescription("负责 Java 后端开发"))
                .doesNotThrowAnyException();
    }

    @Test
    void checkJobDescription_blocked() {
        when(jdbcTemplate.queryForList(anyString(), any(Object.class)))
                .thenReturn(List.of(Map.of("rule_content", "{\"words\":[\"保证就业\"]}")));

        assertThatThrownBy(() -> service.checkJobDescription("我们保证就业"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("保证就业");
    }

    @Test
    void checkJobDescription_invalidRuleIgnored() {
        when(jdbcTemplate.queryForList(anyString(), any(Object.class)))
                .thenReturn(List.of(Map.of("rule_content", "not-json")));

        assertThatCode(() -> service.checkJobDescription("普通岗位描述"))
                .doesNotThrowAnyException();
    }
}
