package com.aitrain.platform.lms.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "exam", schema = "lms")
public class Exam extends BaseEntity {
    private Long classId;
    private String examName;
    private BigDecimal totalScore;
    private BigDecimal passScore;
    private LocalDateTime examAt;
}
