package com.aitrain.platform.common.domain.event.integration;

import com.aitrain.platform.common.domain.event.DomainEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 课程结业事件（学员完成全部课时）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CourseCompletedEvent extends DomainEvent {

    private Long studentId;
    private Long classId;
    private Long courseId;
    private String courseName;
    private Integer totalLessons;

    public CourseCompletedEvent() {
        setType("course.completed");
        setSource("lms-service");
    }
}
