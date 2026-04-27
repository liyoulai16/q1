-- ============================================================
-- 智能办公管理系统数据库初始化脚本
-- 数据库: smart_office
-- 创建时间: 2024
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS smart_office DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE smart_office;

-- ============================================================
-- 创建用户表 sys_user
-- ============================================================
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    nickname VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：1-已删除，0-未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email),
    KEY idx_status (status),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================================
-- 使用说明
-- ============================================================
-- 1. 执行此脚本创建数据库和表
-- 2. 启动后端应用后，通过注册页面 http://localhost:5173/register 创建新用户
-- 3. 使用新创建的用户登录
--
-- 4. BCrypt 密码说明:
--    BCrypt 每次加密相同密码会生成不同的结果（因为包含随机salt）
--    但 Spring Security 的 BCryptPasswordEncoder.matches() 方法可以正确验证
--
-- 5. 如果需要手动创建测试用户，可以使用以下方式：
--    a. 启动应用后通过注册页面注册
--    b. 或使用以下 Java 代码生成 BCrypt 密码：
--       BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
--       String encodedPassword = encoder.encode("123456");
--       System.out.println(encodedPassword);
--       然后手动 INSERT 到数据库中
-- ============================================================
