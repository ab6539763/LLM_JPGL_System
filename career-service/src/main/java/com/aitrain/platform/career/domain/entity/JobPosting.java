package com.aitrain.platform.career.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "job_posting", schema = "career")
public class JobPosting extends BaseEntity {
    private Long companyId;
    private String jobTitle;
    private String jobDescription;
    private String location;
    private String employmentType;
    private String status;
    private LocalDateTime publishedAt;
}
