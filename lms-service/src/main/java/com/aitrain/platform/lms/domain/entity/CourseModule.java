package com.aitrain.platform.lms.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "course_module", schema = "lms", autoResultMap = true)
public class CourseModule extends BaseEntity {
    private Long courseId;
    private String moduleName;
    private Integer sortOrder;
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> knowledgePoints;
}
