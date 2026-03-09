-- ====================================
-- AIHOM BI 数据库初始化脚本
-- ====================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `aihome_bi` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `aihome_bi`;

-- ====================================
-- 1. 用户表
-- ====================================
CREATE TABLE `sys_user` (
  `id` VARCHAR(32) NOT NULL COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码（加密）',
  `realname` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
  `del_flag` TINYINT(1) DEFAULT 0 COMMENT '删除标志：0-未删除，1-已删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ====================================
-- 2. 角色表
-- ====================================
CREATE TABLE `sys_role` (
  `id` VARCHAR(32) NOT NULL COMMENT '主键ID',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
  `del_flag` TINYINT(1) DEFAULT 0 COMMENT '删除标志：0-未删除，1-已删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ====================================
-- 3. 用户角色关联表
-- ====================================
CREATE TABLE `sys_user_role` (
  `id` VARCHAR(32) NOT NULL COMMENT '主键ID',
  `user_id` VARCHAR(32) NOT NULL COMMENT '用户ID',
  `role_id` VARCHAR(32) NOT NULL COMMENT '角色ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ====================================
-- 4. 权限表
-- ====================================
CREATE TABLE `sys_permission` (
  `id` VARCHAR(32) NOT NULL COMMENT '主键ID',
  `permission_code` VARCHAR(100) NOT NULL COMMENT '权限编码',
  `permission_name` VARCHAR(100) NOT NULL COMMENT '权限名称',
  `resource_type` VARCHAR(20) DEFAULT NULL COMMENT '资源类型：menu-菜单，button-按钮',
  `url` VARCHAR(255) DEFAULT NULL COMMENT '资源路径',
  `parent_id` VARCHAR(32) DEFAULT NULL COMMENT '父级ID',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
  `del_flag` TINYINT(1) DEFAULT 0 COMMENT '删除标志：0-未删除，1-已删除',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_permission_code` (`permission_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- ====================================
-- 5. 角色权限关联表
-- ====================================
CREATE TABLE `sys_role_permission` (
  `id` VARCHAR(32) NOT NULL COMMENT '主键ID',
  `role_id` VARCHAR(32) NOT NULL COMMENT '角色ID',
  `permission_id` VARCHAR(32) NOT NULL COMMENT '权限ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- ====================================
-- 初始化数据
-- ====================================

-- 插入默认角色
INSERT INTO `sys_role` (`id`, `role_code`, `role_name`, `description`) VALUES
('1', 'admin', '管理员', '系统管理员，拥有所有权限'),
('2', 'user', '普通用户', '普通用户，拥有基本权限');

-- 插入默认用户（密码：admin123，使用 BCrypt 加密）
-- BCrypt 加密后的密码：$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi
INSERT INTO `sys_user` (`id`, `username`, `password`, `realname`, `status`) VALUES
('1', 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 1);

-- 分配管理员角色
INSERT INTO `sys_user_role` (`id`, `user_id`, `role_id`) VALUES
('1', '1', '1');

-- 插入基础权限
INSERT INTO `sys_permission` (`id`, `permission_code`, `permission_name`, `resource_type`, `url`, `sort_order`) VALUES
('1', 'dashboard', '数据分析', 'menu', '/dashboard', 1),
('2', 'user:list', '用户列表', 'menu', '/user/list', 2),
('3', 'user:add', '添加用户', 'button', NULL, 3),
('4', 'user:edit', '编辑用户', 'button', NULL, 4),
('5', 'user:delete', '删除用户', 'button', NULL, 5);

-- 分配管理员权限
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`) VALUES
('1', '1', '1'),
('2', '1', '2'),
('3', '1', '3'),
('4', '1', '4'),
('5', '1', '5');

-- ====================================
-- 完成
-- ====================================
SELECT '✅ AIHOM BI 数据库初始化完成！' AS message;
