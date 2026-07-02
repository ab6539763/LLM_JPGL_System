package com.aitrain.platform.auth.infrastructure.mapper;

import com.aitrain.platform.auth.domain.entity.SysPermission;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    @Select("""
            SELECT DISTINCT p.* FROM auth.sys_permission p
            INNER JOIN auth.sys_role_permission rp ON p.id = rp.permission_id
            INNER JOIN auth.sys_user_role ur ON rp.role_id = ur.role_id
            WHERE ur.user_id = #{userId} AND p.deleted = 0 AND p.status = 1
            """)
    List<SysPermission> selectByUserId(@Param("userId") Long userId);
}
