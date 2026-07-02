package com.aitrain.platform.common.domain.event.integration;

import com.aitrain.platform.common.domain.event.DomainEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 就业登记核实事件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EmploymentRecordedEvent extends DomainEvent {

    private Long employmentRecordId;
    private Long studentId;
    private String companyName;
    private String position;
    private String employmentType;
    private Boolean verified;

    public EmploymentRecordedEvent() {
        setType("employment.recorded");
        setSource("career-service");
    }
}
