package com.aitrain.platform;

import com.aitrain.platform.admin.interfaces.dto.UpdateConfigRequest;
import com.aitrain.platform.auth.interfaces.dto.LoginRequest;
import com.aitrain.platform.crm.interfaces.dto.CreateFollowRequest;
import com.aitrain.platform.crm.interfaces.dto.CreateLeadRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 合规测试用例（docs/phase1/COMPLIANCE.md §8）。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@EnabledIf("com.aitrain.platform.ComplianceIntegrationTests#isDockerAvailable")
class ComplianceIntegrationTests {

    static boolean isDockerAvailable() {
        return java.nio.file.Files.exists(java.nio.file.Paths.get("/var/run/docker.sock"));
    }

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("ai_training_compliance_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.autoconfigure.exclude",
                () -> "org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration,"
                        + "org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void tcComp001_followWithBannedPhraseShouldBeRejected() throws Exception {
        String token = loginAndGetToken();
        Long leadId = createLead(token);

        CreateFollowRequest follow = new CreateFollowRequest();
        follow.setLeadId(leadId);
        follow.setFollowType("CALL");
        follow.setContent("我们保证就业，欢迎报名");

        mockMvc.perform(post("/api/v1/crm/leads/follow")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(follow)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(2001));
    }

    @Test
    void tcComp004_configUpdateShouldCreateAuditLog() throws Exception {
        String token = loginAndGetToken();

        UpdateConfigRequest request = new UpdateConfigRequest();
        request.setConfigValue("21");

        mockMvc.perform(put("/api/v1/admin/configs/lead.recycle.days")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        MvcResult auditResult = mockMvc.perform(get("/api/v1/admin/audit-logs")
                        .param("module", "admin")
                        .param("action", "CONFIG_UPDATE")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andReturn();

        JsonNode list = objectMapper.readTree(auditResult.getResponse().getContentAsString())
                .get("data").get("list");
        assertTrue(list.size() >= 1, "审计日志应记录参数更新操作");
    }

    private String loginAndGetToken() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setTenantCode("demo");
        request.setUsername("admin");
        request.setPassword("Admin@123456");

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("data").get("accessToken").asText();
    }

    private Long createLead(String token) throws Exception {
        CreateLeadRequest request = new CreateLeadRequest();
        request.setName("合规测试线索");
        request.setMobile("13900001111");
        request.setChannelId(10001L);
        request.setAssignToMe(true);

        MvcResult result = mockMvc.perform(post("/api/v1/crm/leads")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("data").get("id").asLong();
    }
}
