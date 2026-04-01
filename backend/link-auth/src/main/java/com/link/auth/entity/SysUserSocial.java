package com.link.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户社交账号绑定实体
 */
@Data
@TableName("sys_user_social")
public class SysUserSocial {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 社交平台类型 (github/wechat/dingtalk/gitee等)
     */
    private String socialType;

    /**
     * 社交平台用户ID
     */
    private String socialId;

    /**
     * 社交平台用户名
     */
    private String socialUsername;

    /**
     * 社交平台头像
     */
    private String socialAvatar;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
