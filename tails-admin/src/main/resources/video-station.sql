CREATE TABLE IF NOT EXISTS sys_video_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(100) NOT NULL,
    sort INT NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sys_video_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    video_title VARCHAR(200) NOT NULL,
    category_id BIGINT NOT NULL,
    video_oss_url VARCHAR(500) NOT NULL,
    cover_url VARCHAR(500) DEFAULT NULL,
    video_duration BIGINT NOT NULL DEFAULT 0,
    file_size BIGINT NOT NULL,
    upload_user_id BIGINT NOT NULL,
    upload_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status TINYINT NOT NULL DEFAULT 1,
    del_flag TINYINT NOT NULL DEFAULT 0,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_video_category_id (category_id),
    INDEX idx_video_upload_user_id (upload_user_id),
    INDEX idx_video_status (status),
    INDEX idx_video_del_flag (del_flag)
);

CREATE TABLE IF NOT EXISTS sys_video_study_progress (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    video_id BIGINT NOT NULL,
    student_user_id BIGINT NOT NULL,
    last_position_seconds BIGINT NOT NULL DEFAULT 0,
    max_position_seconds BIGINT NOT NULL DEFAULT 0,
    duration_seconds BIGINT NOT NULL DEFAULT 0,
    completed TINYINT NOT NULL DEFAULT 0,
    completed_at DATETIME DEFAULT NULL,
    last_study_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_video_student (video_id, student_user_id),
    INDEX idx_progress_student (student_user_id),
    INDEX idx_progress_video (video_id),
    INDEX idx_progress_last_study_at (last_study_at)
);

INSERT INTO sys_video_category (category_name, sort, status)
VALUES
    ('Java', 1, 1),
    ('Python', 2, 1),
    ('C', 3, 1),
    ('嵌入式', 4, 1),
    ('云计算', 5, 1);
