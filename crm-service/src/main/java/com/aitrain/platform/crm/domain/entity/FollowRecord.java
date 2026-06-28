package com.aitrain.platform.crm.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "follow_record", schema = "crm")
public class FollowRecord extends BaseEntity {
    private Long leadId;
    private String followType;
    private String content;
    private String nextAction;
    private Long followerId;
    private LocalDateTime nextFollowAt;
}
