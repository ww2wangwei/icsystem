package com.indochina.platform.annotation;

import java.lang.annotation.*;

/**
 * 权限验证注解
 * 用于方法级别的权限控制
 *
 * @author system
 * @since 2024-01-01
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {

    /**
     * 权限编码
     * 支持多个权限，满足其中一个即可
     */
    String[] value() default {};

    /**
     * 权限编码（别名）
     */
    String[] permissions() default {};

    /**
     * 逻辑关系
     * AND: 需要同时拥有所有权限
     * OR: 拥有其中一个权限即可
     */
    Logical logical() default Logical.OR;

    /**
     * 是否允许超级管理员跳过权限检查
     */
    boolean allowSuperAdmin() default true;

    /**
     * 权限验证失败时的错误消息
     */
    String message() default "权限不足";

    /**
     * 逻辑关系枚举
     */
    enum Logical {
        /**
         * 逻辑与（需要同时拥有所有权限）
         */
        AND,
        /**
         * 逻辑或（拥有其中一个权限即可）
         */
        OR
    }
}