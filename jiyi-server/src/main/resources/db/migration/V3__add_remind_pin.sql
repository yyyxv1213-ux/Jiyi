-- ============================================================
-- V3 补两个小字段
--
-- 注意：h2（MODE=MySQL）不认一条 ALTER 里改多列，
-- 之前踩过一次，所以这里老老实实一个字段一条语句。
-- ============================================================

-- 待办提前多少分钟提醒，默认 30 分钟
ALTER TABLE `todo` ADD COLUMN `remind_minutes` INT NOT NULL DEFAULT 30;

-- 笔记置顶标记，置顶的排在最前面
ALTER TABLE `note` ADD COLUMN `pinned` INT NOT NULL DEFAULT 0;
