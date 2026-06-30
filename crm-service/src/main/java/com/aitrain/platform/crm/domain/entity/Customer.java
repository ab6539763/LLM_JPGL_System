package com.aitrain.platform.crm.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "customer", schema = "crm", autoResultMap = true)
public class Customer extends BaseEntity {
    private Long leadId;
    private String name;
    private String mobile;
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> tags;
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> profile;
}
