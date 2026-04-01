package com.link.common.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuditLog {

    String module() default "";

    AuditOperation operation();

    String targetIdExpression() default "";

    enum AuditOperation {
        CREATE("新增"),
        UPDATE("修改"),
        DELETE("删除"),
        CHANGE_STATUS("状态变更"),
        CHANGE_PASSWORD("密码修改"),
        GRANT_PERMISSION("权限分配"),
        REVOKE_PERMISSION("权限收回"),
        OTHER("其他");

        private final String label;

        AuditOperation(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }
}
