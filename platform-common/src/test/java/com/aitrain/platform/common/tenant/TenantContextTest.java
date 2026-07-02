package com.aitrain.platform.common.tenant;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TenantContextTest {

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void setAndGetTenantId() {
        TenantContext.setTenantId(1001L);
        assertThat(TenantContext.getTenantId()).isEqualTo(1001L);
    }

    @Test
    void setAndGetUserId() {
        TenantContext.setUserId(3001L);
        assertThat(TenantContext.getUserId()).isEqualTo(3001L);
    }

    @Test
    void clear_removesContext() {
        TenantContext.setTenantId(1001L);
        TenantContext.setUserId(3001L);
        TenantContext.clear();
        assertThat(TenantContext.getTenantId()).isNull();
        assertThat(TenantContext.getUserId()).isNull();
    }
}
