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
    role TINYINT DEFAULT 1 COMMENT '角色：1-普通用户，2-管理员',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：1-已删除，0-未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email),
    KEY idx_status (status),
    KEY idx_role (role),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================================
-- 创建通知公告表 sys_notice
-- ============================================================
DROP TABLE IF EXISTS sys_notice;

CREATE TABLE sys_notice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT COMMENT '公告内容',
    author VARCHAR(50) DEFAULT NULL COMMENT '发布人',
    type TINYINT DEFAULT 1 COMMENT '公告类型：1-通知，2-公告，3-新闻',
    status TINYINT DEFAULT 0 COMMENT '状态：0-草稿，1-已发布，2-已撤销',
    publish_time DATETIME DEFAULT NULL COMMENT '发布时间',
    expire_time DATETIME DEFAULT NULL COMMENT '过期时间',
    link_url VARCHAR(500) DEFAULT NULL COMMENT '跳转链接',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：1-已删除，0-未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_title (title),
    KEY idx_type (type),
    KEY idx_status (status),
    KEY idx_publish_time (publish_time),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知公告表';

-- ============================================================
-- 创建考勤签到表 sys_attendance
-- ============================================================
DROP TABLE IF EXISTS sys_attendance;

CREATE TABLE sys_attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    date DATE NOT NULL COMMENT '考勤日期',
    check_in_time TIME DEFAULT NULL COMMENT '上班签到时间',
    check_out_time TIME DEFAULT NULL COMMENT '下班签退时间',
    status TINYINT DEFAULT 0 COMMENT '状态：0-未签到，1-正常，2-迟到，3-早退，4-缺勤',
    location VARCHAR(255) DEFAULT NULL COMMENT '签到位置',
    remark VARCHAR(500) DEFAULT NULL COMMENT '用户备注',
    admin_comment VARCHAR(1000) DEFAULT NULL COMMENT '管理员批注',
    comment_admin_id BIGINT DEFAULT NULL COMMENT '批注管理员ID',
    comment_time DATETIME DEFAULT NULL COMMENT '批注时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：1-已删除，0-未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_date (date),
    KEY idx_status (status),
    KEY idx_deleted (deleted),
    KEY idx_comment_admin_id (comment_admin_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='考勤签到表';

-- ============================================================
-- 创建文档表 sys_document
-- ============================================================
DROP TABLE IF EXISTS sys_document;

CREATE TABLE sys_document (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '文档标题',
    description VARCHAR(500) DEFAULT NULL COMMENT '文档描述',
    author VARCHAR(50) DEFAULT NULL COMMENT '作者',
    type TINYINT DEFAULT 1 COMMENT '文档类型：1-文档，2-报告，3-合同，4-其他',
    status TINYINT DEFAULT 0 COMMENT '状态：0-草稿，1-已发布，2-已撤销',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    file_type VARCHAR(50) DEFAULT NULL COMMENT '文件类型：pdf, doc, docx, xls, xlsx, ppt, pptx, txt 等',
    file_size BIGINT DEFAULT NULL COMMENT '文件大小（字节）',
    file_url VARCHAR(500) DEFAULT NULL COMMENT '文件访问URL',
    download_count INT DEFAULT 0 COMMENT '下载次数',
    publish_time DATETIME DEFAULT NULL COMMENT '发布时间',
    expire_time DATETIME DEFAULT NULL COMMENT '过期时间',
    keywords VARCHAR(200) DEFAULT NULL COMMENT '关键词，用逗号分隔',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：1-已删除，0-未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_title (title),
    KEY idx_type (type),
    KEY idx_status (status),
    KEY idx_file_type (file_type),
    KEY idx_publish_time (publish_time),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文档管理表';

-- ============================================================
-- 创建请假申请表 sys_leave
-- ============================================================
DROP TABLE IF EXISTS sys_leave;

CREATE TABLE sys_leave (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    type TINYINT NOT NULL COMMENT '请假类型：1-事假，2-病假，3-年假，4-婚假，5-产假，6-丧假，7-其他',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    days DECIMAL(5,1) NOT NULL COMMENT '请假天数',
    reason VARCHAR(1000) NOT NULL COMMENT '请假原因',
    status TINYINT DEFAULT 0 COMMENT '审批状态：0-待审批，1-已通过，2-已拒绝，3-已撤销',
    approver_id BIGINT DEFAULT NULL COMMENT '审批人ID',
    approve_comment VARCHAR(1000) DEFAULT NULL COMMENT '审批意见',
    approve_time DATETIME DEFAULT NULL COMMENT '审批时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：1-已删除，0-未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_user_id (user_id),
    KEY idx_type (type),
    KEY idx_status (status),
    KEY idx_start_time (start_time),
    KEY idx_end_time (end_time),
    KEY idx_deleted (deleted),
    KEY idx_approver_id (approver_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='请假申请表';

-- ============================================================
-- 插入测试数据
-- ============================================================

-- ============================================================
-- 插入默认管理员账号
-- ============================================================
-- 用户名: admin
-- 密码: admin123
-- 角色: 管理员 (role=2)
-- 
-- 注意: 如果BCrypt密码验证失败，请使用以下Java代码生成新密码:
-- 
-- import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
-- 
-- public class GeneratePassword {
--     public static void main(String[] args) {
--         BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
--         String rawPassword = "admin123";
--         String encodedPassword = encoder.encode(rawPassword);
--         System.out.println("原始密码: " + rawPassword);
--         System.out.println("加密后密码: " + encodedPassword);
--     }
-- }
-- 
-- 然后将生成的密码替换下面的password字段值
-- ============================================================
INSERT INTO sys_user (username, password, nickname, email, phone, status, role, create_time, update_time) VALUES
('admin', '$2a$10$Eqvwri9T4MuKb4x3C2XgR.26WvLmQmF6Lb4Nc3Xj5VkH7Yg8Zr9', '系统管理员', 'admin@example.com', '13800138000', 1, 2, NOW(), NOW());

INSERT INTO sys_notice (title, content, author, type, status, publish_time, create_time, update_time) VALUES
('系统升级通知', '尊敬的用户：\n\n为了提升系统性能和用户体验，我们计划于2024年5月1日凌晨2:00-4:00进行系统升级维护。\n\n在此期间，系统将暂停服务，请您提前做好相关工作安排，避免影响您的正常使用。\n\n升级完成后，系统将新增以下功能：\n1. 通知公告模块优化\n2. 页面加载速度提升\n3. 安全漏洞修复\n\n如有任何问题，请联系系统管理员。\n\n感谢您的理解与支持！', '系统管理员', 1, 1, NOW(), NOW(), NOW()),
('关于加强网络安全的公告', '各位同事：\n\n近期发现部分用户存在弱密码、共享账号等安全隐患，为保障系统安全，现做出以下规定：\n\n1. 所有用户必须在一周内修改密码，密码长度不少于8位，包含大小写字母和数字\n2. 禁止多人共享同一账号\n3. 连续5次登录失败将锁定账号30分钟\n4. 发现异常登录请及时联系管理员\n\n请大家严格遵守，共同维护系统安全。', '安全管理部', 2, 1, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY),
('新员工入职培训安排', '各位新入职员工：\n\n欢迎加入我们的团队！为帮助大家尽快熟悉公司环境和工作流程，现将入职培训安排如下：\n\n培训时间：2024年5月10日 上午9:00-12:00\n培训地点：会议室A\n培训内容：\n- 公司规章制度介绍\n- 系统使用培训\n- 安全意识教育\n\n请准时参加，如有特殊情况请提前请假。', '人力资源部', 1, 1, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY);

-- ============================================================
-- 创建任务表 sys_task
-- ============================================================
DROP TABLE IF EXISTS sys_task;

CREATE TABLE sys_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '任务标题',
    description TEXT COMMENT '任务描述',
    creator_id BIGINT NOT NULL COMMENT '创建人ID',
    project_id BIGINT DEFAULT NULL COMMENT '项目ID',
    priority TINYINT DEFAULT 2 COMMENT '优先级：1-低，2-中，3-高，4-紧急',
    status TINYINT DEFAULT 1 COMMENT '状态：1-待开始，2-进行中，3-已完成，4-已取消，5-已暂停',
    progress INT DEFAULT 0 COMMENT '进度（0-100）',
    start_time DATETIME DEFAULT NULL COMMENT '开始时间',
    end_time DATETIME DEFAULT NULL COMMENT '预计结束时间',
    actual_end_time DATETIME DEFAULT NULL COMMENT '实际结束时间',
    parent_id BIGINT DEFAULT NULL COMMENT '父任务ID（用于子任务）',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：1-已删除，0-未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_title (title),
    KEY idx_creator_id (creator_id),
    KEY idx_project_id (project_id),
    KEY idx_priority (priority),
    KEY idx_status (status),
    KEY idx_parent_id (parent_id),
    KEY idx_deleted (deleted),
    KEY idx_start_time (start_time),
    KEY idx_end_time (end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='任务表';

-- ============================================================
-- 创建任务成员表 sys_task_member
-- ============================================================
DROP TABLE IF EXISTS sys_task_member;

CREATE TABLE sys_task_member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role TINYINT DEFAULT 2 COMMENT '角色：1-负责人，2-参与者，3-观察者',
    join_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：1-已删除，0-未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_task_user (task_id, user_id),
    KEY idx_task_id (task_id),
    KEY idx_user_id (user_id),
    KEY idx_role (role),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='任务成员表';

-- ============================================================
-- 创建任务进展记录表 sys_task_progress
-- ============================================================
DROP TABLE IF EXISTS sys_task_progress;

CREATE TABLE sys_task_progress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    user_id BIGINT NOT NULL COMMENT '操作人ID',
    action_type TINYINT NOT NULL COMMENT '操作类型：1-创建，2-更新，3-状态变更，4-进度更新，5-添加成员，6-移除成员，7-评论，8-推进任务',
    action_content TEXT COMMENT '操作内容',
    old_status TINYINT DEFAULT NULL COMMENT '旧状态',
    new_status TINYINT DEFAULT NULL COMMENT '新状态',
    old_progress INT DEFAULT NULL COMMENT '旧进度',
    new_progress INT DEFAULT NULL COMMENT '新进度',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：1-已删除，0-未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_task_id (task_id),
    KEY idx_user_id (user_id),
    KEY idx_action_type (action_type),
    KEY idx_deleted (deleted),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='任务进展记录表';

-- ============================================================
-- 创建项目表 sys_project
-- ============================================================
DROP TABLE IF EXISTS sys_project;

CREATE TABLE sys_project (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(200) NOT NULL COMMENT '项目名称',
    description TEXT COMMENT '项目描述',
    creator_id BIGINT NOT NULL COMMENT '创建人ID',
    logo VARCHAR(500) DEFAULT NULL COMMENT '项目Logo URL',
    status TINYINT DEFAULT 1 COMMENT '状态：1-待开始，2-进行中，3-已完成，4-已取消，5-已暂停',
    progress INT DEFAULT 0 COMMENT '进度（0-100）',
    start_time DATETIME DEFAULT NULL COMMENT '开始时间',
    end_time DATETIME DEFAULT NULL COMMENT '预计结束时间',
    actual_end_time DATETIME DEFAULT NULL COMMENT '实际结束时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：1-已删除，0-未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_name (name),
    KEY idx_creator_id (creator_id),
    KEY idx_status (status),
    KEY idx_deleted (deleted),
    KEY idx_start_time (start_time),
    KEY idx_end_time (end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='项目表';

-- ============================================================
-- 创建项目成员表 sys_project_member
-- ============================================================
DROP TABLE IF EXISTS sys_project_member;

CREATE TABLE sys_project_member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role TINYINT DEFAULT 2 COMMENT '角色：1-负责人，2-参与者，3-观察者',
    join_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：1-已删除，0-未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_project_user (project_id, user_id),
    KEY idx_project_id (project_id),
    KEY idx_user_id (user_id),
    KEY idx_role (role),
    KEY idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='项目成员表';

-- ============================================================
-- 创建项目进展记录表 sys_project_progress
-- ============================================================
DROP TABLE IF EXISTS sys_project_progress;

CREATE TABLE sys_project_progress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    user_id BIGINT NOT NULL COMMENT '操作人ID',
    action_type TINYINT NOT NULL COMMENT '操作类型：1-创建，2-更新，3-状态变更，4-进度更新，5-添加成员，6-移除成员，7-评论，8-推进项目',
    action_content TEXT COMMENT '操作内容',
    old_status TINYINT DEFAULT NULL COMMENT '旧状态',
    new_status TINYINT DEFAULT NULL COMMENT '新状态',
    old_progress INT DEFAULT NULL COMMENT '旧进度',
    new_progress INT DEFAULT NULL COMMENT '新进度',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：1-已删除，0-未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_project_id (project_id),
    KEY idx_user_id (user_id),
    KEY idx_action_type (action_type),
    KEY idx_deleted (deleted),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='项目进展记录表';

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
