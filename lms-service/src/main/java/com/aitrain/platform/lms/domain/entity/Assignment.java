package com.aitrain.platform.lms.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "assignment", schema = "lms")
public class Assignment extends BaseEntity {
    private Long classId;
    private String title;
    private String description;
    private LocalDateTime dueAt;
}
