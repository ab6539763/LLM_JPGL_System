package com.aitrain.platform.crm.domain.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class LeadDomainServiceTest {

    private final LeadDomainService service = new LeadDomainService(null);

    @Test
    void hashMobileShouldBeConsistent() {
        String hash1 = service.hashMobile("13800138000");
        String hash2 = service.hashMobile("13800138000");
        assertEquals(hash1, hash2);
        assertNotEquals("", hash1);
    }
}
