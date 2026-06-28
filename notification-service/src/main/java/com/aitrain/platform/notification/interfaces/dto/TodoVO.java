package com.aitrain.platform.notification.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TodoVO {
    private Long id;
    private String todoType;
    private String title;
    private String bizType;
    private Long bizId;
    private LocalDateTime dueAt;
    private String status;
}
