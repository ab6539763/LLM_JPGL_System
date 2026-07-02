package com.aitrain.platform.crm.domain.service;

import com.aitrain.platform.common.core.exception.BusinessException;
import com.aitrain.platform.crm.domain.entity.Lead;
import com.aitrain.platform.crm.domain.enums.LeadStatus;
import com.aitrain.platform.crm.domain.enums.PoolType;
import com.aitrain.platform.crm.infrastructure.mapper.LeadMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeadDomainServiceTest {

    @Mock
    private LeadMapper leadMapper;

    @InjectMocks
    private LeadDomainService service;

    @Test
    void hashMobileShouldBeConsistent() {
        String hash1 = service.hashMobile("13800138000");
        String hash2 = service.hashMobile("13800138000");
        assertEquals(hash1, hash2);
        assertNotEquals("", hash1);
    }

    @Test
    void checkDuplicate_noConflict() {
        when(leadMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        assertThatCode(() -> service.checkDuplicate(1001L, "abc", null)).doesNotThrowAnyException();
    }

    @Test
    void checkDuplicate_found() {
        Lead existing = new Lead();
        existing.setOwnerId(42L);
        when(leadMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(existing));

        assertThatThrownBy(() -> service.checkDuplicate(1001L, "abc", null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("42");
    }

    @Test
    void assignToPrivate_setsOwnerAndRecycle() {
        Lead lead = new Lead();
        service.assignToPrivate(lead, 10L, 7);

        assertThat(lead.getOwnerId()).isEqualTo(10L);
        assertThat(lead.getPoolType()).isEqualTo(PoolType.PRIVATE.name());
        assertThat(lead.getStatus()).isEqualTo(LeadStatus.ASSIGNED.name());
        assertThat(lead.getRecycleAt()).isNotNull();
    }

    @Test
    void releaseToPublic_clearsOwner() {
        Lead lead = new Lead();
        lead.setOwnerId(10L);
        lead.setPoolType(PoolType.PRIVATE.name());
        lead.setStatus(LeadStatus.ASSIGNED.name());

        service.releaseToPublic(lead);

        assertThat(lead.getOwnerId()).isNull();
        assertThat(lead.getPoolType()).isEqualTo(PoolType.PUBLIC.name());
        assertThat(lead.getStatus()).isEqualTo(LeadStatus.NEW.name());
        assertThat(lead.getRecycleAt()).isNull();
    }

    @Test
    void markFollowing_updatesStatus() {
        Lead lead = new Lead();
        lead.setStatus(LeadStatus.ASSIGNED.name());

        service.markFollowing(lead);

        assertThat(lead.getStatus()).isEqualTo(LeadStatus.FOLLOWING.name());
        assertThat(lead.getLastFollowAt()).isNotNull();
    }

    @Test
    void markConverted_setsConverted() {
        Lead lead = new Lead();
        service.markConverted(lead);

        assertThat(lead.getStatus()).isEqualTo(LeadStatus.CONVERTED.name());
        assertThat(lead.getRecycleAt()).isNull();
    }
}
