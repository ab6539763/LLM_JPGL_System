package com.aitrain.platform.common.domain.event.integration;

import com.aitrain.platform.common.domain.event.DomainEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 线索分配事件（跨模块集成契约）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LeadAssignedEvent extends DomainEvent {

    private Long leadId;
    private Long ownerId;
    private String poolType;

    public LeadAssignedEvent() {
        setType("lead.assigned");
        setSource("crm-service");
    }
}
