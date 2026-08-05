-- 论坛系统数据库初始化脚本
-- 适用于 MySQL 8.0+
-- 字符集：utf8mb4

CREATE DATABASE IF NOT EXISTS `forum_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `forum_db`;

-- 1. 用户表 (t_user)
DROP TABLE IF EXISTS `t_user`;
CREATE TABLE `t_user` (
    `id` bigint(20) NOT NULL COMMENT '主键ID',
    `username` varchar(50) NOT NULL COMMENT '用户名',
    `password` varchar(100) NOT NULL COMMENT '密码(BCrypt加密)',
    `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
    `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
    `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
    `role` varchar(20) NOT NULL DEFAULT 'USER' COMMENT '角色: USER, ADMIN',
    `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
    `login_ip` varchar(50) DEFAULT NULL COMMENT '最后登录IP',
    `login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
    `version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    `is_deleted` tinyint(4) NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_email` (`email`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 分类/版块表 (t_category)
DROP TABLE IF EXISTS `t_category`;
CREATE TABLE `t_category` (
    `id` bigint(20) NOT NULL COMMENT '主键ID',
    `name` varchar(50) NOT NULL COMMENT '分类名称',
    `description` varchar(255) DEFAULT NULL COMMENT '分类描述',
    `sort_order` int(11) NOT NULL DEFAULT 0 COMMENT '排序值',
    `icon` varchar(100) DEFAULT NULL COMMENT '图标',
    `is_deleted` tinyint(4) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_sort` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- 3. 帖子主表 (t_post) - 垂直分表之主表
DROP TABLE IF EXISTS `t_post`;
CREATE TABLE `t_post` (
    `id` bigint(20) NOT NULL COMMENT '主键ID',
    `title` varchar(200) NOT NULL COMMENT '标题',
    `summary` varchar(500) DEFAULT NULL COMMENT '摘要(前200字)',
    `author_id` bigint(20) NOT NULL COMMENT '作者ID',
    `author_name` varchar(50) NOT NULL COMMENT '作者名(冗余)',
    `category_id` bigint(20) NOT NULL COMMENT '分类ID',
    `category_name` varchar(50) NOT NULL COMMENT '分类名(冗余)',
    `view_count` int(11) NOT NULL DEFAULT 0 COMMENT '浏览量',
    `comment_count` int(11) NOT NULL DEFAULT 0 COMMENT '评论数',
    `like_count` int(11) NOT NULL DEFAULT 0 COMMENT '点赞数',
    `is_top` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否置顶: 0-否, 1-是',
    `is精华` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否精华: 0-否, 1-是',
    `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态: 0-审核中, 1-发布, 2-回收站',
    `is_deleted` tinyint(4) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_author` (`author_id`),
    KEY `idx_category` (`category_id`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子主表';

-- 4. 帖子内容表 (t_post_content) - 垂直分表之详情表
DROP TABLE IF EXISTS `t_post_content`;
CREATE TABLE `t_post_content` (
    `post_id` bigint(20) NOT NULL COMMENT '帖子ID(主键)',
    `content` longtext NOT NULL COMMENT '帖子正文内容(Markdown/HTML)',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子内容表';

-- 5. 评论表 (t_comment)
DROP TABLE IF EXISTS `t_comment`;
CREATE TABLE `t_comment` (
    `id` bigint(20) NOT NULL COMMENT '主键ID',
    `post_id` bigint(20) NOT NULL COMMENT '帖子ID',
    `user_id` bigint(20) NOT NULL COMMENT '评论者ID',
    `username` varchar(50) NOT NULL COMMENT '评论者名',
    `parent_id` bigint(20) DEFAULT 0 COMMENT '父评论ID(0表示一级评论)',
    `root_id` bigint(20) DEFAULT 0 COMMENT '根评论ID(用于楼中楼)',
    `content` varchar(1000) NOT NULL COMMENT '评论内容',
    `like_count` int(11) NOT NULL DEFAULT 0 COMMENT '点赞数',
    `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态: 0-审核中, 1-正常',
    `is_deleted` tinyint(4) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_post` (`post_id`),
    KEY `idx_parent` (`parent_id`),
    KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 6. 附件表 (t_attachment)
DROP TABLE IF EXISTS `t_attachment`;
CREATE TABLE `t_attachment` (
    `id` bigint(20) NOT NULL COMMENT '主键ID',
    `post_id` bigint(20) DEFAULT NULL COMMENT '关联帖子ID',
    `user_id` bigint(20) NOT NULL COMMENT '上传者ID',
    `file_name` varchar(255) NOT NULL COMMENT '原始文件名',
    `file_url` varchar(500) NOT NULL COMMENT '文件URL',
    `file_size` bigint(20) DEFAULT 0 COMMENT '文件大小(bytes)',
    `file_type` varchar(50) DEFAULT NULL COMMENT '文件类型(MIME)',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_post` (`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='附件表';

-- 7. 操作日志表 (t_operation_log)
DROP TABLE IF EXISTS `t_operation_log`;
CREATE TABLE `t_operation_log` (
    `id` bigint(20) NOT NULL COMMENT '主键ID',
    `user_id` bigint(20) DEFAULT NULL COMMENT '操作用户ID',
    `username` varchar(50) DEFAULT NULL COMMENT '操作用户名',
    `module` varchar(50) DEFAULT NULL COMMENT '操作模块',
    `action` varchar(50) DEFAULT NULL COMMENT '操作行为',
    `ip` varchar(50) DEFAULT NULL COMMENT '操作IP',
    `param` text COMMENT '请求参数',
    `result` text COMMENT '返回结果',
    `time_cost` int(11) DEFAULT 0 COMMENT '耗时(ms)',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`),
    KEY `idx_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ================= 初始化数据 =================

-- 1. 插入默认管理员账号 (密码: admin123, BCrypt加密后)
-- BCrypt("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH") -> 示例哈希，实际请使用代码生成
INSERT INTO `t_user` (`id`, `username`, `password`, `nickname`, `role`, `status`) 
VALUES (1, 'admin', '$2a$10$7JBvVz.qWqX.wqX.wqX.wqX.wqX.wqX.wqX.wqX.wqX.wqX.wqX.wqX', '系统管理员', 'ADMIN', 1);

-- 2. 插入默认分类
INSERT INTO `t_category` (`id`, `name`, `description`, `sort_order`) VALUES 
(1, '技术交流', '讨论Java, Python, Go等技术话题', 1),
(2, '生活随笔', '分享日常生活点滴', 2),
(3, '求职招聘', '发布招聘信息或求职意向', 3),
(4, '灌水专区', '自由发言，严禁广告', 4);

-- 3. 插入测试帖子 (可选)
-- INSERT INTO `t_post` ... 

COMMIT;
