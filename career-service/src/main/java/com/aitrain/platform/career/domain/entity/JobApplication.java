package com.aitrain.platform.career.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "job_application", schema = "career")
public class JobApplication extends BaseEntity {
    private Long studentId;
    private Long jobId;
    private String status;
    private LocalDateTime appliedAt;
    private String remark;
}
