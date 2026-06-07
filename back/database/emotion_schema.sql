-- ========================================
-- 情感画像系统 - 数据库建表脚本
-- MySQL 8.0+
-- ========================================

USE `hug_mom`;

-- ========================================
-- 12. 用户情感画像表 (hm_emotion_profile)
-- ========================================
DROP TABLE IF EXISTS `hm_emotion_profile`;
CREATE TABLE `hm_emotion_profile` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `profile_id` VARCHAR(64) NOT NULL COMMENT '画像唯一标识（业务主键）',
  `user_id` VARCHAR(64) NOT NULL COMMENT '所属用户ID',
  `total_hugs` INT(11) DEFAULT 0 COMMENT '总拥抱次数',
  `avg_hug_duration` DECIMAL(10,2) DEFAULT 0.00 COMMENT '平均拥抱时长（毫秒）',
  `emotion_distribution` JSON DEFAULT NULL COMMENT '情感标签分布（JSON格式）',
  `time_distribution` JSON DEFAULT NULL COMMENT '使用时间段分布（JSON格式）',
  `emotion_trend` JSON DEFAULT NULL COMMENT '情感趋势数据（JSON格式）',
  `current_mood` VARCHAR(32) DEFAULT NULL COMMENT '当前情绪状态',
  `low_period_days` INT(11) DEFAULT 0 COMMENT '连续低谷天数',
  `is_low_period` TINYINT(1) DEFAULT 0 COMMENT '是否处于情感低谷期（1:是 0:否）',
  `memorial_score` DECIMAL(5,2) DEFAULT 0.00 COMMENT '纪念空间需求评分（0-100）',
  `need_memorial` TINYINT(1) DEFAULT 0 COMMENT '是否推荐使用纪念空间（1:是 0:否）',
  `last_analyze_time` DATETIME DEFAULT NULL COMMENT '最后分析时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_profile_id` (`profile_id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_is_low_period` (`is_low_period`),
  KEY `idx_need_memorial` (`need_memorial`),
  KEY `idx_last_analyze_time` (`last_analyze_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户情感画像表';

-- ========================================
-- 13. 暖心文案推送记录表 (hm_emotion_push_record)
-- ========================================
DROP TABLE IF EXISTS `hm_emotion_push_record`;
CREATE TABLE `hm_emotion_push_record` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `push_id` VARCHAR(64) NOT NULL COMMENT '推送记录唯一标识（业务主键）',
  `user_id` VARCHAR(64) NOT NULL COMMENT '所属用户ID',
  `push_type` VARCHAR(32) NOT NULL COMMENT '推送类型（low_period:低谷期 comfort:安慰 encouragement:鼓励）',
  `content` TEXT NOT NULL COMMENT '推送文案内容',
  `emotion_tag` VARCHAR(32) DEFAULT NULL COMMENT '情感标签',
  `is_read` TINYINT(1) DEFAULT 0 COMMENT '是否已读（1:是 0:否）',
  `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
  `push_time` DATETIME NOT NULL COMMENT '推送时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_push_id` (`push_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_push_type` (`push_type`),
  KEY `idx_is_read` (`is_read`),
  KEY `idx_push_time` (`push_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='暖心文案推送记录表';

-- ========================================
-- 14. 成员拥抱提醒表 (hm_member_hug_reminder)
-- ========================================
DROP TABLE IF EXISTS `hm_member_hug_reminder`;
CREATE TABLE `hm_member_hug_reminder` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `reminder_id` VARCHAR(64) NOT NULL COMMENT '提醒唯一标识（业务主键）',
  `user_id` VARCHAR(64) NOT NULL COMMENT '所属用户ID',
  `member_id` VARCHAR(64) NOT NULL COMMENT '成员ID',
  `member_nickname` VARCHAR(32) DEFAULT NULL COMMENT '成员昵称（冗余字段）',
  `days_without_hug` INT(11) DEFAULT 0 COMMENT '未拥抱天数',
  `reminder_content` TEXT NOT NULL COMMENT '提醒内容',
  `is_sent` TINYINT(1) DEFAULT 0 COMMENT '是否已发送（1:是 0:否）',
  `is_read` TINYINT(1) DEFAULT 0 COMMENT '是否已读（1:是 0:否）',
  `send_time` DATETIME DEFAULT NULL COMMENT '发送时间',
  `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_reminder_id` (`reminder_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_member_id` (`member_id`),
  KEY `idx_is_sent` (`is_sent`),
  KEY `idx_is_read` (`is_read`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成员拥抱提醒表';

-- ========================================
-- 初始化情感画像测试数据
-- ========================================

-- 插入测试用户情感画像
INSERT INTO `hm_emotion_profile` (
  `profile_id`, `user_id`, `total_hugs`, `avg_hug_duration`, 
  `emotion_distribution`, `time_distribution`, `emotion_trend`, 
  `current_mood`, `low_period_days`, `is_low_period`, 
  `memorial_score`, `need_memorial`, `last_analyze_time`
) VALUES (
  'profile_test_001', 'user_test', 28, 3200.50,
  '{"温暖": 15, "思念": 8, "感恩": 3, "开心": 2}',
  '{"morning": 5, "afternoon": 12, "evening": 8, "night": 3}',
  '[{"date": "2026-05-01", "score": 85}, {"date": "2026-05-15", "score": 72}, {"date": "2026-06-01", "score": 65}]',
  '平静', 0, 0,
  35.50, 0, '2026-06-07 10:00:00'
);

-- 插入测试推送记录
INSERT INTO `hm_emotion_push_record` (
  `push_id`, `user_id`, `push_type`, `content`, `emotion_tag`, `is_read`, `push_time`
) VALUES (
  'push_test_001', 'user_test', 'encouragement', 
  '每一天都是新的开始，给远方的妈妈一个温暖的拥抱吧！', 
  '鼓励', 0, '2026-06-07 09:00:00'
);

-- ========================================
-- 执行完毕
-- ========================================
