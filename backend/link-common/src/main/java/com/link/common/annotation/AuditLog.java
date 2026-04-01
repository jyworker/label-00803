package com.link.common.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuditLog {

    String module() default "";

    AuditType type() default AuditType.UPDATE;

    int targetIdIndex() default 0;

    enum AuditType {
        INSERT("新增"),
        UPDATE("修改"),
        DELETE("删除"),
        STATUS_CHANGE("状态变更");

        private final String label;

        AuditType(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }
}
