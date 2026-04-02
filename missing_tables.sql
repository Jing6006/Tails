-- 创建考勤记录表
USE tails;
CREATE TABLE IF NOT EXISTS attendance (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '主键 ID',
    student_id INT UNSIGNED NOT NULL COMMENT '学生 ID',
    student_name VARCHAR(10) COMMENT '学生姓名',
    clazz_name VARCHAR(30) COMMENT '班级名称',
    attendance_date DATE NOT NULL COMMENT '考勤日期',
    check_in_time DATETIME COMMENT '签到时间',
    check_out_time DATETIME COMMENT '签退时间',
    INDEX idx_student_date (student_id, attendance_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤记录表';

-- 创建考勤配置表
CREATE TABLE IF NOT EXISTS attendance_config (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '主键 ID',
    work_start_time VARCHAR(10) COMMENT '上班时间，如 09:00',
    work_end_time VARCHAR(10) COMMENT '下班时间，如 18:00'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤配置表';

-- 初始化考勤配置默认值
INSERT INTO attendance_config (work_start_time, work_end_time) VALUES ('09:00', '18:00');

-- 创建论坛分类表
CREATE TABLE IF NOT EXISTS forum_category (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '主键 ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    display_order INT UNSIGNED DEFAULT 0 COMMENT '显示顺序',
    create_time DATETIME COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='论坛分类表';

-- 初始化论坛分类数据
INSERT INTO forum_category (name, display_order, create_time) VALUES
('学习交流', 1, NOW()),
('生活娱乐', 2, NOW()),
('失物招领', 3, NOW()),
('其他', 4, NOW());

-- 创建论坛帖子表
CREATE TABLE IF NOT EXISTS forum_post (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '主键 ID',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    content TEXT NOT NULL COMMENT '内容',
    images VARCHAR(1000) COMMENT '图片列表（多张图片逗号分隔）',
    category_id INT UNSIGNED COMMENT '分类 ID',
    category_name VARCHAR(50) COMMENT '分类名称',
    student_id INT UNSIGNED NOT NULL COMMENT '发帖学生 ID',
    student_name VARCHAR(10) NOT NULL COMMENT '发帖学生姓名',
    view_count INT UNSIGNED DEFAULT 0 COMMENT '浏览量',
    like_count INT UNSIGNED DEFAULT 0 COMMENT '点赞数',
    comment_count INT UNSIGNED DEFAULT 0 COMMENT '评论数',
    is_top TINYINT UNSIGNED DEFAULT 0 COMMENT '是否置顶 (0:否 1:是)',
    status TINYINT UNSIGNED DEFAULT 1 COMMENT '状态 (0:下架 1:已发布)',
    create_time DATETIME NOT NULL COMMENT '发布时间',
    update_time DATETIME COMMENT '更新时间',
    INDEX idx_category (category_id),
    INDEX idx_student (student_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='论坛帖子表';

-- 创建论坛评论表
CREATE TABLE IF NOT EXISTS forum_comment (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '主键 ID',
    post_id INT UNSIGNED NOT NULL COMMENT '帖子 ID',
    content TEXT NOT NULL COMMENT '评论内容',
    image VARCHAR(255) COMMENT '评论图片',
    student_id INT UNSIGNED NOT NULL COMMENT '评论学生 ID',
    student_name VARCHAR(10) NOT NULL COMMENT '评论学生姓名',
    create_time DATETIME NOT NULL COMMENT '评论时间',
    INDEX idx_post (post_id),
    INDEX idx_student (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='论坛评论表';

-- 创建论坛点赞记录表
CREATE TABLE IF NOT EXISTS forum_like (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '主键 ID',
    student_id INT UNSIGNED NOT NULL COMMENT '学生 ID',
    post_id INT UNSIGNED NOT NULL COMMENT '帖子 ID',
    create_time DATETIME NOT NULL COMMENT '点赞时间',
    UNIQUE KEY uk_student_post (student_id, post_id),
    INDEX idx_post (post_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='论坛点赞记录表';

-- 创建绩效扣分记录表
CREATE TABLE IF NOT EXISTS student_performance_log (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '主键 ID',
    student_id INT UNSIGNED NOT NULL COMMENT '学生 ID',
    student_name VARCHAR(10) NOT NULL COMMENT '学生姓名',
    score INT NOT NULL COMMENT '扣分值',
    reason VARCHAR(500) NOT NULL COMMENT '扣分原因',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    INDEX idx_student (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生绩效扣分记录表';

-- 创建请假申请表
CREATE TABLE IF NOT EXISTS leave_apply (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '主键 ID',
    student_id INT UNSIGNED NOT NULL COMMENT '学生 ID',
    student_name VARCHAR(10) NOT NULL COMMENT '学生姓名',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    reason VARCHAR(500) NOT NULL COMMENT '请假事由',
    status TINYINT UNSIGNED DEFAULT 0 COMMENT '审核状态 (0:待审核 1:已通过 2:已拒绝)',
    create_time DATETIME NOT NULL COMMENT '申请时间',
    INDEX idx_student (student_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请假申请表';
ALTER TABLE student
    ADD COLUMN username VARCHAR(20) COMMENT '用户名' AFTER clazz_id,
    ADD COLUMN password VARCHAR(32) COMMENT '密码' AFTER username;