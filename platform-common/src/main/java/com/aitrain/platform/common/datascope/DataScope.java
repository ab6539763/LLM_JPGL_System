package com.aitrain.platform.common.datascope;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数据权限注解，标注在 Mapper 方法上，由拦截器追加 SQL 条件。
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataScope {

    /** 部门字段别名，如 d.dept_id */
    String deptAlias() default "";

    /** 校区字段别名，如 c.campus_id */
    String campusAlias() default "";

    /** 用户字段别名，如 u.owner_id */
    String userAlias() default "";
}
