package com.aitrain.platform.common.audit;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作审计注解，标注在需要留痕的 Service 或 Controller 方法上。
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Audited {

    /** 业务模块 */
    String module();

    /** 操作动作 */
    String action();

    /** 目标类型 */
    String targetType() default "";

    /** SpEL 表达式，解析目标 ID */
    String targetId() default "";
}
