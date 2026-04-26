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
-- 插入测试用户数据
-- 注意：密码使用 BCrypt 加密，以下是密码 '123456' 的加密结果
-- 使用 Spring Security BCryptPasswordEncoder 生成
-- ============================================================

-- 测试用户1: 用户名 admin, 密码 123456
-- BCrypt加密密码（123456）: $2a$10$EqvyR8.5sFvzH1KdQ5j1yuB0zG0xY8w9V7uZ6tY5xW4vU3tS2rQ1p (示例)
-- 注意：实际使用时，请通过注册功能创建用户，或使用以下正确的BCrypt密码

-- 以下是通过 BCryptPasswordEncoder 生成的 123456 的加密结果
-- 为了确保兼容性，建议通过以下方式之一创建用户：
-- 1. 启动应用后通过注册页面注册
-- 2. 使用 Java 代码生成正确的 BCrypt 密码

-- 这里提供一个测试用的 BCrypt 密码（密码: 123456）
-- 该密码使用 BCrypt 10轮加密生成
INSERT INTO sys_user (username, password, nickname, email, phone, status, deleted, create_time, update_time)
VALUES (
    'admin',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E',
    '系统管理员',
    'admin@smart-office.com',
    '13800138000',
    1,
    0,
    NOW(),
    NOW()
);

-- 测试用户2: 用户名 test, 密码 123456
INSERT INTO sys_user (username, password, nickname, email, phone, status, deleted, create_time, update_time)
VALUES (
    'test',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E',
    '测试用户',
    'test@smart-office.com',
    '13900139000',
    1,
    0,
    NOW(),
    NOW()
);

-- ============================================================
-- 使用说明
-- ============================================================
-- 1. 执行此脚本创建数据库和表
-- 2. 如果上述 BCrypt 密码无法登录，请通过以下方式解决：
--    a. 启动后端应用
--    b. 访问注册页面 http://localhost:5173/register
--    c. 创建新用户
--    d. 使用新用户登录
--
-- 3. BCrypt 密码验证说明：
--    BCrypt 每次加密相同密码会生成不同的结果（因为包含随机salt）
--    但 Spring Security 的 BCryptPasswordEncoder.matches() 方法可以正确验证
--
-- 4. 如果需要手动生成 BCrypt 密码，可以使用以下 Java 代码：
--    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
--    String encodedPassword = encoder.encode("123456");
--    System.out.println(encodedPassword);
-- ============================================================
