package com.aitrain.platform.common.domain.event.integration;

import com.aitrain.platform.common.domain.event.DomainEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 学员建档事件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class StudentCreatedEvent extends DomainEvent {

    private Long studentId;
    private String studentNo;
    private Long orderId;
    private Long leadId;
    private String name;

    public StudentCreatedEvent() {
        setType("student.created");
        setSource("student-service");
    }
}
