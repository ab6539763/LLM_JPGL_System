package com.aitrain.platform.crm.domain.event;

import com.aitrain.platform.common.domain.event.DomainEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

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
