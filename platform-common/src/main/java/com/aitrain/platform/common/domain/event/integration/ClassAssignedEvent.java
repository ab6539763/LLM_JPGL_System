package com.aitrain.platform.common.domain.event.integration;

import com.aitrain.platform.common.domain.event.DomainEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 学员分班事件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ClassAssignedEvent extends DomainEvent {

    private Long studentId;
    private Long classId;
    private String className;

    public ClassAssignedEvent() {
        setType("class.assigned");
        setSource("student-service");
    }
}
