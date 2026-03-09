-- AIHOM 审批系统数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS approval_boot DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE approval_boot;

-- 审批主表
DROP TABLE IF EXISTS `app_project`;
CREATE TABLE `app_project` (
  `id` varchar(32) NOT NULL COMMENT '主键',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `title` varchar(255) DEFAULT NULL COMMENT '申请标题',
  `content` text COMMENT '申请内容',
  `type` varchar(50) DEFAULT NULL COMMENT '申请类型',
  `applicant` varchar(50) DEFAULT NULL COMMENT '申请人账号',
  `status` varchar(20) DEFAULT NULL COMMENT '状态',
  `current_approver` varchar(50) DEFAULT NULL COMMENT '当前审批人',
  PRIMARY KEY (`id`),
  KEY `idx_title` (`title`),
  KEY `idx_type` (`type`),
  KEY `idx_status` (`status`),
  KEY `idx_applicant` (`applicant`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批主表';

-- 审批流转记录表
DROP TABLE IF EXISTS `app_record`;
CREATE TABLE `app_record` (
  `id` varchar(32) NOT NULL COMMENT '主键',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `project_id` varchar(32) DEFAULT NULL COMMENT '关联主表ID',
  `operator` varchar(50) DEFAULT NULL COMMENT '操作人',
  `action` varchar(50) DEFAULT NULL COMMENT '操作动作',
  `comment` varchar(500) DEFAULT NULL COMMENT '审批意见',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流转记录表';

-- 插入测试数据
INSERT INTO `app_project` (`id`, `create_by`, `create_time`, `title`, `content`, `type`, `applicant`, `status`, `current_approver`) VALUES
('1', 'admin', NOW(), '请假申请', '因个人原因需要请假3天', '请假', 'zhangsan', '待审批', 'admin'),
('2', 'admin', NOW(), '费用报销', '报销办公用品费用500元', '报销', 'lisi', '已通过', 'admin'),
('3', 'admin', NOW(), '加班申请', '申请周末加班2天', '加班', 'wangwu', '已驳回', 'admin');

INSERT INTO `app_record` (`id`, `update_time`, `project_id`, `operator`, `action`, `comment`) VALUES
('1', NOW(), '1', 'zhangsan', '提交申请', '提交了请假申请'),
('2', NOW(), '1', 'admin', '审批', '同意请假'),
('3', NOW(), '2', 'lisi', '提交申请', '提交了报销申请'),
('4', NOW(), '2', 'admin', '审批', '同意报销'),
('5', NOW(), '3', 'wangwu', '提交申请', '提交了加班申请'),
('6', NOW(), '3', 'admin', '审批', '项目紧张，暂不批准');
