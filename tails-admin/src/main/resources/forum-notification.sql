-- 论坛回复 + 未读通知 增量迁移脚本
-- 执行前请先备份 forum_comment 表

-- 1. forum_comment 增加回复关系字段
ALTER TABLE `forum_comment`
  ADD COLUMN `parent_id` INT UNSIGNED NULL DEFAULT NULL COMMENT '父评论 ID（顶级评论为 NULL）' AFTER `post_id`,
  ADD COLUMN `reply_to_user_id` INT UNSIGNED NULL DEFAULT NULL COMMENT '被回复用户 ID' AFTER `student_name`,
  ADD COLUMN `reply_to_user_name` VARCHAR(20) NULL DEFAULT NULL COMMENT '被回复用户姓名' AFTER `reply_to_user_id`,
  ADD INDEX `idx_parent`(`parent_id`);

-- 2. 论坛通知表
DROP TABLE IF EXISTS `forum_notification`;
CREATE TABLE `forum_notification` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` INT UNSIGNED NOT NULL COMMENT '接收人 ID',
  `type` VARCHAR(20) NOT NULL COMMENT 'comment=帖子被评论, reply=评论被回复',
  `post_id` INT UNSIGNED NOT NULL,
  `comment_id` INT UNSIGNED NULL,
  `from_user_id` INT UNSIGNED NOT NULL,
  `from_user_name` VARCHAR(20) NOT NULL,
  `content_preview` VARCHAR(120) NULL,
  `is_read` TINYINT NOT NULL DEFAULT 0,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_user_unread` (`user_id`, `is_read`),
  INDEX `idx_post` (`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='论坛通知表';
