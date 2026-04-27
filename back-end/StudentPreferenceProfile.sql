CREATE TABLE IF NOT EXISTS student_preference_profile (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id INT NOT NULL UNIQUE COMMENT '学生用户ID（关联user.user_id）',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/SUBMITTED',
    grade VARCHAR(10) DEFAULT NULL COMMENT 'G1/G2/G3',
    subject_selection_type VARCHAR(20) DEFAULT NULL COMMENT 'EXPECTED/CONFIRMED',
    selected_subjects_json JSON DEFAULT NULL COMMENT '选科数组JSON',
    basic_level VARCHAR(20) DEFAULT NULL COMMENT '基础水平 LOW/MEDIUM/HIGH',
    preferred_resource_types_json JSON DEFAULT NULL COMMENT '偏好资源形式JSON数组',
    preferred_question_types_json JSON DEFAULT NULL COMMENT '偏好题型JSON数组',
    study_habit VARCHAR(30) DEFAULT NULL COMMENT '学习习惯',
    active_time_slot VARCHAR(20) DEFAULT NULL COMMENT '活跃时间段',
    avg_daily_duration VARCHAR(20) DEFAULT NULL COMMENT '平均每日学习时长',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='学生学习偏好档案表';
