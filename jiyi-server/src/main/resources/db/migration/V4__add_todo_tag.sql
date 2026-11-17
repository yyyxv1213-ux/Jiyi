-- ============================================================
-- V4 待办也要能挂标签
--
-- 做标签聚合页的时候发现待办没有标签关联，记录和笔记都有，
-- 只有待办是漏的，补一张中间表。同样是一条语句一个改动。
-- ============================================================

CREATE TABLE IF NOT EXISTS `todo_tag` (
  `id`      BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `todo_id` BIGINT NOT NULL COMMENT '待办ID',
  `tag_id`  BIGINT NOT NULL COMMENT '标签ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_todo_tag` (`todo_id`, `tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='待办标签关联表';
