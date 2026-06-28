package com.aitrain.platform.crm.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LeadVO {
    private Long id;
    private String leadNo;
    private Long channelId;
    private String channelName;
    private String name;
    private String mobile;
    private Long intendedCourseId;
    private Long ownerId;
    private String poolType;
    private String status;
    private LocalDateTime lastFollowAt;
    private LocalDateTime nextFollowAt;
    private LocalDateTime recycleAt;
    private String utmSource;
    private String utmCampaign;
    private LocalDateTime createdAt;
}
