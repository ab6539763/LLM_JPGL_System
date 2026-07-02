package com.aitrain.platform.notification.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageVO {
    private Long id;
    private String channel;
    private String title;
    private String content;
    private Integer readStatus;
    private String bizType;
    private Long bizId;
    private LocalDateTime createdAt;
}
