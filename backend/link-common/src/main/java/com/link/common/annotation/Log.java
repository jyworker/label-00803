package com.link.common.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {

    /**
     * 模块名称
     */
    String module() default "";

    /**
     * 操作类型
     */
    OperationType type() default OperationType.OTHER;

    /**
     * 操作类型枚举
     */
    enum OperationType {
        INSERT("新增"),
        UPDATE("修改"),
        DELETE("删除"),
        QUERY("查询"),
        EXPORT("导出"),
        IMPORT("导入"),
        LOGIN("登录"),
        LOGOUT("登出"),
        OTHER("其他");

        private final String label;

        OperationType(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }
}
