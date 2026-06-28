package com.aitrain.platform.lms.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "exam_score", schema = "lms")
public class ExamScore extends BaseEntity {
    private Long examId;
    private Long studentId;
    private BigDecimal score;
    private Boolean passed;
}
