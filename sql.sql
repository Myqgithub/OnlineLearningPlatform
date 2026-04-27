SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `user`;
DROP TABLE IF EXISTS teacher;
DROP TABLE IF EXISTS student;

CREATE TABLE `user` (
                        user_id INT NOT NULL AUTO_INCREMENT,
                        username VARCHAR(64) UNIQUE NOT NULL,
                        phone CHAR(11) UNIQUE NOT NULL,
                        email VARCHAR(64) UNIQUE DEFAULT NULL,
                        password_hash VARCHAR(255) NOT NULL,
                        real_name VARCHAR(64) DEFAULT NULL,
                        gender CHAR(1) DEFAULT NULL,
                        age INT DEFAULT NULL,
                        role ENUM('teacher','student','admin') NOT NULL,
                        province VARCHAR(64) DEFAULT NULL,
                        city VARCHAR(64) DEFAULT NULL,
                        area VARCHAR(64) DEFAULT NULL,
                        created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                            ON UPDATE CURRENT_TIMESTAMP,
                        PRIMARY KEY (user_id)
);

CREATE TABLE teacher (
                         user_id INT NOT NULL,
                         school VARCHAR(64) DEFAULT NULL,
                         subject VARCHAR(4) DEFAULT NULL,
                         years SMALLINT UNSIGNED DEFAULT NULL,
                         title VARCHAR(5) DEFAULT NULL,
                         description VARCHAR(500) DEFAULT NULL,
                         PRIMARY KEY (`user_id`),
                         FOREIGN KEY (`user_id`) REFERENCES `user`(`user_id`) ON DELETE CASCADE
);

CREATE TABLE student (
                         user_id INT NOT NULL,
                         school VARCHAR(64) DEFAULT NULL,
                         grade TINYINT UNSIGNED DEFAULT NULL,
                         PRIMARY KEY (`user_id`),
                         FOREIGN KEY (`user_id`) REFERENCES `user`(`user_id`) ON DELETE CASCADE
);

CREATE TABLE learning_resource (
                                   resource_id          BIGINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
                                   title                VARCHAR(200) NOT NULL,
                                   description          TEXT,
                                   cover_image          VARCHAR(255),

                                   resource_type        ENUM('course', 'exercise', 'file') NOT NULL,
                                   file_type            ENUM('pdf','docx','pptx','video','other') NULL COMMENT 'resource_type为file时使用',

                                   `subject`            SMALLINT NOT NULL,
                                   difficulty           ENUM('beginner', 'easy', 'medium', 'hard', 'expert') NOT NULL,
                                   duration_minutes     INT NULL,

                                   file_path            VARCHAR(500) NULL,
                                   file_size            BIGINT NULL,

                                   teacher_id           INT NOT NULL,
                                   `status`             ENUM('draft','published','offline') DEFAULT 'published',

                                   view_count           INT DEFAULT 0,
                                   download_count       INT DEFAULT 0,
                                   like_count           INT DEFAULT 0,

                                   created_at           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   updated_at           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                                   INDEX idx_subject_diff (`subject`, difficulty),
                                   INDEX idx_teacher (teacher_id),
                                   INDEX idx_resource_type (resource_type),
                                   INDEX idx_view_count (view_count),
                                   INDEX idx_download_like (download_count, like_count)
);

CREATE TABLE course_section (
                                section_id           BIGINT PRIMARY KEY AUTO_INCREMENT,
                                resource_id          BIGINT NOT NULL,
                                section_title        VARCHAR(200) NOT NULL,
                                section_order        INT NOT NULL,

                                video_url            VARCHAR(500) NULL,
                                video_duration       INT NULL,

                                created_at           DATETIME DEFAULT CURRENT_TIMESTAMP,
                                updated_at           DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                                FOREIGN KEY (resource_id) REFERENCES learning_resource(resource_id) ON DELETE CASCADE,
                                UNIQUE KEY uk_resource_order (resource_id, section_order)
);

CREATE TABLE course_attachment (
                                     attachment_id        BIGINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
                                     resource_id          BIGINT NOT NULL,
                                     section_id           BIGINT NULL,
                                     file_name            VARCHAR(255) NOT NULL,
                                     file_path            VARCHAR(500) NOT NULL,
                                     file_type            VARCHAR(20) NOT NULL,
                                     file_size            BIGINT NOT NULL,
                                     is_main              TINYINT(1) DEFAULT 0,

                                     created_at           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                     FOREIGN KEY (resource_id) REFERENCES `learning_resource`(resource_id) ON DELETE CASCADE,
                                     FOREIGN KEY (section_id) REFERENCES `course_section`(section_id) ON DELETE SET NULL
);

CREATE TABLE exercise_set (
                                set_id               BIGINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
                                title                VARCHAR(200) NOT NULL,
                                description          TEXT,
                                resource_id          BIGINT NULL COMMENT '关联的学习资源ID（NULL表示独立练习）',
                                teacher_id           INT NOT NULL,

                                total_score          INT NOT NULL DEFAULT 100,
                                duration_minutes     INT NULL,
                                pass_score           INT NULL,

                                set_type             ENUM('chapter_practice', 'course_end', 'independent') NOT NULL DEFAULT 'independent',
                                status               ENUM('draft','published','offline') DEFAULT 'published',

                                view_count           INT DEFAULT 0,
                                submit_count         INT DEFAULT 0,

                                created_at           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                updated_at           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                                FOREIGN KEY (resource_id) REFERENCES `learning_resource`(resource_id) ON DELETE SET NULL,
                                INDEX idx_resource (resource_id),
                                INDEX idx_teacher (teacher_id)
);

CREATE TABLE exercise (
                            exercise_id          BIGINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
                            set_id               BIGINT NOT NULL,
                            question_order       INT NOT NULL,

                            title                VARCHAR(200) NULL,
                            content              TEXT NOT NULL,
                            exercise_type        ENUM('single_choice','multiple_choice','indefinite_choice','fill_blank','subjective') NOT NULL,

                            `options`            JSON NULL,
                            correct_answer       JSON NULL,
                            answer_analysis      TEXT NULL,

                            score                INT NOT NULL DEFAULT 5,
                            difficulty           ENUM('beginner', 'easy', 'medium', 'hard', 'expert'),

                            created_at           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                            FOREIGN KEY (set_id) REFERENCES `exercise_set`(set_id) ON DELETE CASCADE,
                            UNIQUE KEY uk_set_order (set_id, question_order)
);

CREATE TABLE exercise_record (
                                 exercise_record_id   BIGINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
                                 user_id              INT NOT NULL,
                                 set_id               BIGINT NOT NULL,
                                 exercise_id          BIGINT NOT NULL,

                                 user_answer          TEXT NULL,
                                 score_obtained       INT NULL,
                                 is_correct           TINYINT(1) NULL COMMENT '客观题是否正确',

                                 submit_time          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 review_status        ENUM('pending','reviewed') DEFAULT 'pending',

                                 FOREIGN KEY (user_id) REFERENCES `user`(user_id),
                                 FOREIGN KEY (set_id) REFERENCES `exercise_set`(set_id),
                                 FOREIGN KEY (exercise_id) REFERENCES `exercise`(exercise_id),
                                 INDEX idx_user_set (user_id, set_id)
);

CREATE TABLE tag (
                     tag_id               BIGINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
                     tag_name             VARCHAR(50) NOT NULL UNIQUE,
                     tag_type             ENUM('subject','difficulty','resource_type','custom') NOT NULL,
                     created_at           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE resource_tag (
                              resource_id          BIGINT NOT NULL,
                              tag_id               BIGINT NOT NULL,

                              PRIMARY KEY (resource_id, tag_id),
                              FOREIGN KEY (resource_id) REFERENCES `learning_resource`(resource_id) ON DELETE CASCADE,
                              FOREIGN KEY (tag_id) REFERENCES `tag`(tag_id) ON DELETE CASCADE
);

CREATE TABLE resource_like (
                               id                   BIGINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
                               resource_id          BIGINT NOT NULL,
                               user_id              INT NOT NULL,
                               created_at           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               UNIQUE KEY uk_resource_user_like (resource_id, user_id),
                               FOREIGN KEY (resource_id) REFERENCES learning_resource(resource_id) ON DELETE CASCADE,
                               FOREIGN KEY (user_id) REFERENCES `user`(user_id) ON DELETE CASCADE
);

CREATE TABLE resource_favorite (
                                   id                BIGINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
                                   resource_id       BIGINT NOT NULL,
                                   user_id           INT NOT NULL,
                                   created_at        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   UNIQUE KEY uk_resource_user_favorite (resource_id, user_id),
                                   FOREIGN KEY (resource_id) REFERENCES learning_resource(resource_id) ON DELETE CASCADE,
                                   FOREIGN KEY (user_id) REFERENCES `user`(user_id) ON DELETE CASCADE
);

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

DROP TABLE IF EXISTS user_behavior_event;
DROP TABLE IF EXISTS user_study_duration_daily;
DROP TABLE IF EXISTS study_duration_record;

CREATE TABLE user_behavior_event (
                                    event_id BIGINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
                                    user_id INT NOT NULL,
                                    resource_id BIGINT NOT NULL,
                                    resource_type VARCHAR(20) NOT NULL,
                                    action VARCHAR(30) NOT NULL,
                                    duration_seconds INT NULL,
                                    page VARCHAR(50) NULL,
                                    section_id BIGINT NULL,
                                    keyword VARCHAR(200) NULL,
                                    filters_json VARCHAR(1000) NULL,
                                    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    INDEX idx_user_time (user_id, created_at),
                                    INDEX idx_resource_time (resource_id, created_at),
                                    INDEX idx_action_time (action, created_at),
                                    FOREIGN KEY (user_id) REFERENCES `user`(user_id) ON DELETE CASCADE
) COMMENT='用户行为事件表（浏览/学习心跳等）';

CREATE TABLE user_study_duration_daily (
                                         id BIGINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
                                         user_id INT NOT NULL,
                                         resource_id BIGINT NOT NULL,
                                         resource_type VARCHAR(20) NOT NULL,
                                         study_date DATE NOT NULL,
                                         duration_seconds INT NOT NULL DEFAULT 0,
                                         updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                         UNIQUE KEY uk_user_resource_day (user_id, resource_id, resource_type, study_date),
                                         INDEX idx_user_day (user_id, study_date),
                                         FOREIGN KEY (user_id) REFERENCES `user`(user_id) ON DELETE CASCADE
) COMMENT='用户按天累计学习时长（秒）';

CREATE TABLE user_tag_weight (
                                id BIGINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
                                user_id INT NOT NULL,
                                tag_type VARCHAR(30) NOT NULL COMMENT 'SUBJECT/RESOURCE_TYPE/QUESTION_TYPE/KEYWORD/OTHER',
                                tag_key VARCHAR(120) NOT NULL COMMENT '如 SUBJECT_2 / RESOURCE_TYPE_course / QUESTION_TYPE_SINGLE_CHOICE',
                                weight DOUBLE NOT NULL DEFAULT 0,
                                source VARCHAR(30) NOT NULL COMMENT 'EXPLICIT/IMPLICIT/MERGED',
                                updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                UNIQUE KEY uk_user_tag_source (user_id, tag_type, tag_key, source),
                                INDEX idx_user_weight (user_id, weight),
                                FOREIGN KEY (user_id) REFERENCES `user`(user_id) ON DELETE CASCADE
) COMMENT='用户标签权重表（加权+衰减后持久化）';

CREATE TABLE user_portrait (
                              user_id INT PRIMARY KEY NOT NULL,
                              portrait_json JSON NOT NULL,
                              updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                              FOREIGN KEY (user_id) REFERENCES `user`(user_id) ON DELETE CASCADE
) COMMENT='用户画像汇总（Top 标签 + 解释信息）';

DROP TABLE IF EXISTS user_resource_interaction;
DROP TABLE IF EXISTS resource_similarity;

CREATE TABLE user_resource_interaction (
                                          id BIGINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
                                          user_id INT NOT NULL,
                                          resource_id BIGINT NOT NULL,

                                          window_days INT NOT NULL DEFAULT 30 COMMENT '统计时间窗（天）',
                                          window_start DATETIME NOT NULL COMMENT '窗口起始时间（now-window_days）',
                                          window_end DATETIME NOT NULL COMMENT '窗口结束时间（一般为now）',

                                          study_seconds INT NOT NULL DEFAULT 0 COMMENT '窗口内学习时长（秒）',
                                          view_count INT NOT NULL DEFAULT 0 COMMENT '窗口内浏览次数（VIEW）',
                                          search_count INT NOT NULL DEFAULT 0 COMMENT '窗口内搜索次数（SEARCH命中该资源的次数，可选）',

                                          liked TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否点赞过',
                                          favorited TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否收藏过',

                                          positive TINYINT(1) NOT NULL DEFAULT 0 COMMENT '隐式正反馈R_ui（0/1）',
                                          score DOUBLE NOT NULL DEFAULT 0 COMMENT '隐式强度分数（可选，后续加权用）',
                                          last_interaction_time DATETIME NULL COMMENT '最后一次交互时间',

                                          updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                                          UNIQUE KEY uk_user_resource_window (user_id, resource_id, window_days),
                                          INDEX idx_user_positive (user_id, positive),
                                          INDEX idx_resource_positive (resource_id, positive),
                                          INDEX idx_user_score (user_id, score),
                                          FOREIGN KEY (user_id) REFERENCES `user`(user_id) ON DELETE CASCADE,
                                          FOREIGN KEY (resource_id) REFERENCES learning_resource(resource_id) ON DELETE CASCADE
) COMMENT='用户-资源交互汇总（用于ItemCF隐式反馈矩阵与倒排表）';

CREATE TABLE resource_similarity (
                                    id BIGINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
                                    resource_id_a BIGINT NOT NULL,
                                    resource_id_b BIGINT NOT NULL,
                                    window_days INT NOT NULL DEFAULT 30,
                                    similarity DOUBLE NOT NULL DEFAULT 0 COMMENT 'S_ij 相似度（余弦）',
                                    co_users INT NOT NULL DEFAULT 0 COMMENT '|N(i)∩N(j)|',
                                    users_a INT NOT NULL DEFAULT 0 COMMENT '|N(i)|',
                                    users_b INT NOT NULL DEFAULT 0 COMMENT '|N(j)|',
                                    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                                    UNIQUE KEY uk_pair_window (resource_id_a, resource_id_b, window_days),
                                    INDEX idx_a_sim (resource_id_a, similarity),
                                    INDEX idx_b_sim (resource_id_b, similarity),
                                    FOREIGN KEY (resource_id_a) REFERENCES learning_resource(resource_id) ON DELETE CASCADE,
                                    FOREIGN KEY (resource_id_b) REFERENCES learning_resource(resource_id) ON DELETE CASCADE
) COMMENT='资源相似度邻居表（ItemCF，可离线/增量计算后写入）';

CREATE TABLE recommend_feedback (
                                  id BIGINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
                                  user_id INT NOT NULL,
                                  resource_id BIGINT NOT NULL,
                                  action VARCHAR(20) NOT NULL COMMENT 'LIKE/DISLIKE/LEARNED',
                                  scene VARCHAR(50) NULL,
                                  request_id VARCHAR(64) NULL,
                                  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                  UNIQUE KEY uk_user_resource (user_id, resource_id),
                                  INDEX idx_user_action_time (user_id, action, updated_at),
                                  FOREIGN KEY (user_id) REFERENCES `user`(user_id) ON DELETE CASCADE,
                                  FOREIGN KEY (resource_id) REFERENCES learning_resource(resource_id) ON DELETE CASCADE
) COMMENT='推荐结果反馈（用于负反馈降权与评估）';

CREATE TABLE user_similarity (
                                id BIGINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
                                user_id_a INT NOT NULL,
                                user_id_b INT NOT NULL,
                                window_days INT NOT NULL DEFAULT 30,
                                similarity DOUBLE NOT NULL DEFAULT 0,
                                co_resources INT NOT NULL DEFAULT 0,
                                resources_a INT NOT NULL DEFAULT 0,
                                resources_b INT NOT NULL DEFAULT 0,
                                updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                UNIQUE KEY uk_pair_window (user_id_a, user_id_b, window_days),
                                INDEX idx_a_sim (user_id_a, similarity),
                                FOREIGN KEY (user_id_a) REFERENCES `user`(user_id) ON DELETE CASCADE,
                                FOREIGN KEY (user_id_b) REFERENCES `user`(user_id) ON DELETE CASCADE
) COMMENT='用户相似度邻居表（UserCF离线计算）';

SET FOREIGN_KEY_CHECKS = 1;