package com.aitrain.platform.crm.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "lead", schema = "crm")
public class Lead extends BaseEntity {
    private String leadNo;
    private Long channelId;
    private String name;
    private String mobile;
    private String mobileHash;
    private Long intendedCourseId;
    private Long ownerId;
    private String poolType;
    private String status;
    private LocalDateTime lastFollowAt;
    private LocalDateTime nextFollowAt;
    private LocalDateTime recycleAt;
    private String utmSource;
    private String utmCampaign;
    private Long duplicateOf;
}
