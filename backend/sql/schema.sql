-- Link 数据库初始化脚本
-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `link` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `link`;

SET NAMES utf8mb4;

-- ----------------------------
-- 用户表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT '' COMMENT '昵称',
    `email` VARCHAR(100) DEFAULT '' COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT '' COMMENT '手机号',
    `avatar` VARCHAR(255) DEFAULT '' COMMENT '头像',
    `gender` TINYINT DEFAULT 0 COMMENT '性别 0-未知 1-男 2-女',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-正常',
    `remark` VARCHAR(500) DEFAULT '' COMMENT '备注',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志 0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ----------------------------
-- 角色表
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `id` BIGINT NOT NULL COMMENT '角色ID',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `role_key` VARCHAR(50) NOT NULL COMMENT '角色标识',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-正常',
    `remark` VARCHAR(500) DEFAULT '' COMMENT '备注',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- ----------------------------
-- 菜单表
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
    `id` BIGINT NOT NULL COMMENT '菜单ID',
    `menu_name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID',
    `path` VARCHAR(200) DEFAULT '' COMMENT '路由路径',
    `component` VARCHAR(200) DEFAULT '' COMMENT '组件路径',
    `perms` VARCHAR(100) DEFAULT '' COMMENT '权限标识',
    `icon` VARCHAR(100) DEFAULT '' COMMENT '菜单图标',
    `menu_type` CHAR(1) DEFAULT 'M' COMMENT '菜单类型 M-目录 C-菜单 F-按钮',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `visible` TINYINT DEFAULT 1 COMMENT '是否可见 0-隐藏 1-显示',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-正常',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜单表';

-- ----------------------------
-- 用户角色关联表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- ----------------------------
-- 角色菜单关联表
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色菜单关联表';

-- ----------------------------
-- 用户社交账号绑定表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_social`;
CREATE TABLE `sys_user_social` (
    `id` BIGINT NOT NULL COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `social_type` VARCHAR(50) NOT NULL COMMENT '社交平台类型',
    `social_id` VARCHAR(100) NOT NULL COMMENT '社交平台用户ID',
    `social_username` VARCHAR(100) DEFAULT '' COMMENT '社交平台用户名',
    `social_avatar` VARCHAR(500) DEFAULT '' COMMENT '社交平台头像',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_social` (`social_type`, `social_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户社交账号绑定表';

-- ----------------------------
-- 操作日志表
-- ----------------------------
DROP TABLE IF EXISTS `sys_operation_log`;
CREATE TABLE `sys_operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `module` VARCHAR(50) DEFAULT '' COMMENT '模块',
    `operation` VARCHAR(50) DEFAULT '' COMMENT '操作类型',
    `method` VARCHAR(200) DEFAULT '' COMMENT '方法名',
    `params` TEXT COMMENT '请求参数',
    `ip` VARCHAR(50) DEFAULT '' COMMENT 'IP地址',
    `cost_time` INT DEFAULT 0 COMMENT '耗时(ms)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ----------------------------
-- 审计日志表
-- ----------------------------
DROP TABLE IF EXISTS `audit_log`;
CREATE TABLE `audit_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
    `username` VARCHAR(50) DEFAULT '' COMMENT '操作人用户名',
    `module` VARCHAR(50) DEFAULT '' COMMENT '模块',
    `operation` VARCHAR(50) DEFAULT '' COMMENT '操作类型',
    `service_method` VARCHAR(200) DEFAULT '' COMMENT '服务方法',
    `target_id` VARCHAR(100) DEFAULT '' COMMENT '目标记录ID',
    `old_value` TEXT COMMENT '修改前的值(JSON)',
    `new_value` TEXT COMMENT '修改后的值(JSON)',
    `ip` VARCHAR(50) DEFAULT '' COMMENT 'IP地址',
    `status` TINYINT DEFAULT 1 COMMENT '操作状态 0-失败 1-成功',
    `error_msg` VARCHAR(500) DEFAULT '' COMMENT '失败信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_target_id` (`target_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审计日志表';

-- ----------------------------
-- AI 对话表
-- ----------------------------
DROP TABLE IF EXISTS `ai_conversation`;
CREATE TABLE `ai_conversation` (
    `id` BIGINT NOT NULL COMMENT '对话ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `title` VARCHAR(200) DEFAULT '' COMMENT '对话标题',
    `model` VARCHAR(50) DEFAULT 'gpt-3.5-turbo' COMMENT '使用的模型',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI对话表';

-- ----------------------------
-- AI 消息表
-- ----------------------------
DROP TABLE IF EXISTS `ai_message`;
CREATE TABLE `ai_message` (
    `id` BIGINT NOT NULL COMMENT '消息ID',
    `conversation_id` BIGINT NOT NULL COMMENT '对话ID',
    `role` VARCHAR(20) NOT NULL COMMENT '角色 user/assistant/system',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_conversation_id` (`conversation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI消息表';

-- ----------------------------
-- 初始化数据
-- ----------------------------

-- 管理员用户 (密码: admin123)
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `status`) VALUES
(1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '超级管理员', 1);

-- 角色
INSERT INTO `sys_role` (`id`, `role_name`, `role_key`, `sort`, `status`) VALUES
(1, '超级管理员', 'admin', 1, 1),
(2, '普通用户', 'user', 2, 1);

-- 用户角色关联
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1, 1);

-- 菜单
INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `path`, `component`, `perms`, `icon`, `menu_type`, `sort`, `visible`, `status`) VALUES
-- 系统管理
(1, '系统管理', 0, '/system', '', '', 'Setting', 'M', 1, 1, 1),
(101, '用户管理', 1, 'user', 'system/user/index', 'system:user:list', 'User', 'C', 1, 1, 1),
(102, '角色管理', 1, 'role', 'system/role/index', 'system:role:list', 'UserFilled', 'C', 2, 1, 1),
(103, '菜单管理', 1, 'menu', 'system/menu/index', 'system:menu:list', 'Menu', 'C', 3, 1, 1),
-- 用户管理按钮
(1011, '用户新增', 101, '', '', 'system:user:add', '', 'F', 1, 1, 1),
(1012, '用户修改', 101, '', '', 'system:user:edit', '', 'F', 2, 1, 1),
(1013, '用户删除', 101, '', '', 'system:user:delete', '', 'F', 3, 1, 1),
-- 角色管理按钮
(1021, '角色新增', 102, '', '', 'system:role:add', '', 'F', 1, 1, 1),
(1022, '角色修改', 102, '', '', 'system:role:edit', '', 'F', 2, 1, 1),
(1023, '角色删除', 102, '', '', 'system:role:delete', '', 'F', 3, 1, 1),
-- 菜单管理按钮
(1031, '菜单新增', 103, '', '', 'system:menu:add', '', 'F', 1, 1, 1),
(1032, '菜单修改', 103, '', '', 'system:menu:edit', '', 'F', 2, 1, 1),
(1033, '菜单删除', 103, '', '', 'system:menu:delete', '', 'F', 3, 1, 1),
-- AI 助手
(2, 'AI 助手', 0, '/ai', '', '', 'ChatDotRound', 'M', 2, 1, 1),
(201, 'AI 对话', 2, 'chat', 'ai/chat/index', '', 'ChatLineRound', 'C', 1, 1, 1);

-- 角色菜单关联 (管理员拥有所有菜单)
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, 1), (1, 101), (1, 102), (1, 103),
(1, 1011), (1, 1012), (1, 1013),
(1, 1021), (1, 1022), (1, 1023),
(1, 1031), (1, 1032), (1, 1033),
(1, 2), (1, 201);

-- 普通用户菜单
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, 2), (2, 201);
