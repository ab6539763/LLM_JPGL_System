package com.aitrain.platform.common.domain.event.integration;

import com.aitrain.platform.common.domain.event.DomainEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 课消事件（驱动财务收入确认）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LessonConsumedEvent extends DomainEvent {

    private Long consumptionId;
    private Long studentId;
    private Long scheduleId;
    private Integer lessonIndex;
    private BigDecimal consumedHours;
    private BigDecimal consumedAmount;
    private String idempotentKey;

    public LessonConsumedEvent() {
        setType("lesson.consumed");
        setSource("lms-service");
    }
}
