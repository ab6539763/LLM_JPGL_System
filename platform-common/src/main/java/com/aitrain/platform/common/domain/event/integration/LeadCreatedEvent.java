package com.aitrain.platform.common.domain.event.integration;

import com.aitrain.platform.common.domain.event.DomainEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class LeadCreatedEvent extends DomainEvent {

    private Long leadId;
    private String leadNo;
    private String name;
    private Long channelId;

    public LeadCreatedEvent() {
        setType("lead.created");
        setSource("crm-service");
    }
}
