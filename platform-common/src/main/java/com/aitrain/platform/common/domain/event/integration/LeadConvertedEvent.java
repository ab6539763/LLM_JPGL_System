package com.aitrain.platform.common.domain.event.integration;

import com.aitrain.platform.common.domain.event.DomainEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class LeadConvertedEvent extends DomainEvent {

    private Long leadId;
    private Long customerId;
    private Long opportunityId;

    public LeadConvertedEvent() {
        setType("lead.converted");
        setSource("crm-service");
    }
}
