-- ============================================================
-- V2 徽章字典初始数据
-- 这几个是系统内置的，用户不能删。
-- rule_type 对应后端 AchievementService 里的判定分支。
-- ============================================================

INSERT INTO `badge_dict` (`code`, `name`, `description`, `icon`, `rule_type`, `threshold`) VALUES
('FIRST_RECORD', '第一笔',    '写下第一条成长记录',       'sprout', 'record_count', 1),
('WEEK_STREAK',  '七日不断',  '连续记录满 7 天',          'flame',  'streak_days',  7),
('MONTH_STREAK', '月满',      '连续记录满 30 天',         'moon',   'streak_days',  30),
('GROWTH_100',   '百点',      '累计成长值达到 100',       'gem',    'growth_total', 100),
('GROWTH_500',   '五百点',    '累计成长值达到 500',       'crown',  'growth_total', 500),
('GOAL_FIRST',   '旗开得胜',  '完成第一个目标',           'flag',   'goal_done',    1),
('NOTE_10',      '笔耕不辍',  '累计写满 10 篇笔记',       'pen',    'note_count',   10);
