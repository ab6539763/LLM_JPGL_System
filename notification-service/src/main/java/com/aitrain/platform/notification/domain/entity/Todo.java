package com.aitrain.platform.notification.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "todo", schema = "notification")
public class Todo extends BaseEntity {
    private Long assigneeId;
    private String todoType;
    private String title;
    private String bizType;
    private Long bizId;
    private LocalDateTime dueAt;
    private String status;
}
