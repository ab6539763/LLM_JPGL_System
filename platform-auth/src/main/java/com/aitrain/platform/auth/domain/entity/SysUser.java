package com.aitrain.platform.auth.domain.entity;

import com.aitrain.platform.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 系统用户实体。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "sys_user", schema = "auth")
public class SysUser extends BaseEntity {

    private String username;
    private String passwordHash;
    private String realName;
    private String mobile;
    private String email;
    private Long campusId;
    private Long deptId;
    private Integer status;
    private LocalDateTime lastLoginAt;
}
