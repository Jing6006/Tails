CREATE TABLE IF NOT EXISTS student_warning_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    warning_type VARCHAR(50) NOT NULL,
    warning_month CHAR(7) NOT NULL,
    risk_level VARCHAR(20) NOT NULL,
    warning_title VARCHAR(100) NOT NULL,
    warning_reason VARCHAR(255) NOT NULL,
    metric_snapshot VARCHAR(255) DEFAULT NULL,
    status VARCHAR(20) NOT NULL,
    handler_id INT DEFAULT NULL,
    handled_time DATETIME DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_student_warning_month (student_id, warning_type, warning_month),
    KEY idx_warning_student (student_id),
    KEY idx_warning_month (warning_month),
    KEY idx_warning_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;