-- =========================================================
-- 轻量化校园作业溯源与智能查重管理系统 - 数据库初始化脚本
-- 数据库: MySQL 8.x
-- =========================================================

CREATE DATABASE IF NOT EXISTS plagiarism_check DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE plagiarism_check;

-- 用户表
CREATE TABLE `user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `student_id` VARCHAR(50) DEFAULT NULL COMMENT '学号/工号',
    `department` VARCHAR(100) DEFAULT NULL COMMENT '学院/部门',
    `role` TINYINT DEFAULT 0 COMMENT '角色：0-学生 1-教师',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-正常 1-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 作业表
CREATE TABLE `assignment` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '发布者ID',
    `title` VARCHAR(200) NOT NULL COMMENT '作业标题',
    `content` TEXT COMMENT '作业内容',
    `type` VARCHAR(20) DEFAULT 'text' COMMENT '作业类型：text-文本 code-代码',
    `deadline` VARCHAR(50) DEFAULT NULL COMMENT '截止时间',
    `requirements` TEXT COMMENT '作业要求',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-未发布 1-已发布 2-已截止 3-已结束',
    `max_score` INT DEFAULT 100 COMMENT '满分',
    `submit_count` INT DEFAULT 0 COMMENT '已提交人数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业表';

-- 作业提交表
CREATE TABLE `assignment_submission` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `assignment_id` BIGINT NOT NULL COMMENT '作业ID',
    `user_id` BIGINT NOT NULL COMMENT '提交者ID',
    `content` TEXT COMMENT '作业内容（文本或代码）',
    `file_type` VARCHAR(50) DEFAULT NULL COMMENT '文件类型',
    `file_name` VARCHAR(200) DEFAULT NULL COMMENT '文件名',
    `score` INT DEFAULT NULL COMMENT '得分',
    `feedback` TEXT COMMENT '教师反馈',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-未批改 1-已批改 2-已评分',
    `submit_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    KEY `idx_assignment_id` (`assignment_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业提交表';

-- 查重记录表
CREATE TABLE `plagiarism_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `assignment_id` BIGINT NOT NULL COMMENT '作业ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '提交者ID',
    `similarity` VARCHAR(50) DEFAULT NULL COMMENT '相似度',
    `result` VARCHAR(50) DEFAULT NULL COMMENT '查重结果',
    `details` TEXT COMMENT '详细信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    KEY `idx_assignment_id` (`assignment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='查重记录表';

-- 查重报告表
CREATE TABLE `plagiarism_report` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `assignment_id` BIGINT NOT NULL COMMENT '作业ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `plagiarism_record_id` BIGINT DEFAULT NULL COMMENT '查重记录ID',
    `similarity` VARCHAR(50) DEFAULT NULL COMMENT '相似度',
    `result` TEXT COMMENT '查重结果',
    `matched_texts` TEXT COMMENT '匹配的文本片段（JSON数组）',
    `report_type` VARCHAR(20) DEFAULT NULL COMMENT '报告类型：PDF/Excel',
    `generate_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    KEY `idx_assignment_id` (`assignment_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='查重报告表';

-- 溯源记录表
CREATE TABLE `trace_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `assignment_id` BIGINT NOT NULL COMMENT '作业ID',
    `user_id` BIGINT NOT NULL COMMENT '操作用户ID',
    `operation` VARCHAR(50) NOT NULL COMMENT '操作类型：提交/修改/查重等',
    `details` TEXT COMMENT '操作详情',
    `hash` VARCHAR(64) DEFAULT NULL COMMENT '数据哈希值',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    KEY `idx_assignment_id` (`assignment_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='溯源记录表';

-- 插入默认管理员账号（密码: 123456，BCrypt加密）
INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `status`)
VALUES ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '管理员', 1, 0);
