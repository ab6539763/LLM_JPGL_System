package com.aitrain.platform.notification.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "message", schema = "notification")
public class Message extends BaseEntity {
    private Long receiverId;
    private String channel;
    private String title;
    private String content;
    private Integer readStatus;
    private String bizType;
    private Long bizId;
}
