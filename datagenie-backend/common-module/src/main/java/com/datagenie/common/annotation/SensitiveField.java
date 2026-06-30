package com.datagenie.common.annotation;

import com.datagenie.common.enums.SensitiveType;

import java.lang.annotation.*;

/**
 * 敏感字段标记注解
 * 用于标记需要脱敏的字段，系统启动时会自动扫描并同步到配置表
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SensitiveField {

    /**
     * 脱敏类型
     */
    SensitiveType type();

    /**
     * 是否默认启用（默认为true）
     * 如果为false，则写入数据库时enabled=0，需人工开启
     */
    boolean enabled() default true;
}
