package com.link.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("audit_log")
public class AuditLogEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String username;

    private String module;

    private String operation;

    private String serviceMethod;

    private String targetId;

    private String oldValue;

    private String newValue;

    private String ip;

    private Integer status;

    private String errorMsg;

    private LocalDateTime createTime;
}
