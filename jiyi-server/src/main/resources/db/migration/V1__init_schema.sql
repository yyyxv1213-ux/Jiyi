-- ============================================================
-- V1 初始化表结构
-- 迹忆 · 个人成长记录与目标管理系统
-- 兼容 MySQL 5.7/8.x 与 H2（MODE=MySQL）
--
-- 记几个约定：
-- 1. 主键统一 BIGINT 自增，接口出去会被转成字符串，避免前端精度问题
-- 2. 逻辑删除统一 deleted 0/1
-- 3. 时间字段统一 create_time / update_time，update_time 在 java 里填
-- ============================================================

-- ----------------------------
-- 1. 用户表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`     VARCHAR(64)  NOT NULL COMMENT '登录用户名',
  `password`     VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
  `nickname`     VARCHAR(64)  NOT NULL COMMENT '昵称',
  `avatar`       VARCHAR(255) DEFAULT NULL COMMENT '头像地址，留空就用默认的',
  `signature`    VARCHAR(200) DEFAULT NULL COMMENT '个性签名',
  `motto`        VARCHAR(200) DEFAULT NULL COMMENT '目标宣言',
  `total_growth` INT          NOT NULL DEFAULT 0 COMMENT '累计成长值',
  `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`      INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除 0 正常 1 已删',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 2. 标签表（用户自己维护，记录/笔记都能挂）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `tag` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT      NOT NULL COMMENT '归属用户',
  `name`        VARCHAR(32) NOT NULL COMMENT '标签名',
  `color`       VARCHAR(16) NOT NULL DEFAULT '#5B8C7B' COMMENT '标签颜色',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted`     INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tag_user_name` (`user_id`, `name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';

-- ----------------------------
-- 3. 成长记录表
-- 四维：内容 + 标签 + 情绪 + 成长值，mood 范围 -5~5，growth_value 0~10
-- ----------------------------
CREATE TABLE IF NOT EXISTS `growth_record` (
  `id`           BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`      BIGINT   NOT NULL COMMENT '归属用户',
  `content`      TEXT     NOT NULL COMMENT '记录内容',
  `mood`         INT      NOT NULL DEFAULT 0 COMMENT '情绪值 -5 ~ 5',
  `growth_value` INT      NOT NULL DEFAULT 0 COMMENT '成长值 0 ~ 10',
  `record_date`  DATE     NOT NULL COMMENT '记录归属日期，热力图按这个算',
  `create_time`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`      INT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_record_user_date` (`user_id`, `record_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成长记录表';

-- ----------------------------
-- 4. 记录-标签关联
-- ----------------------------
CREATE TABLE IF NOT EXISTS `record_tag` (
  `id`        BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `record_id` BIGINT NOT NULL COMMENT '记录ID',
  `tag_id`    BIGINT NOT NULL COMMENT '标签ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_record_tag` (`record_id`, `tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='记录标签关联表';

-- ----------------------------
-- 5. 笔记本
-- ----------------------------
CREATE TABLE IF NOT EXISTS `note_book` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT      NOT NULL COMMENT '归属用户',
  `name`        VARCHAR(64) NOT NULL COMMENT '笔记本名称',
  `sort_no`     INT         NOT NULL DEFAULT 0 COMMENT '排序，越小越靠前',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted`     INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_notebook_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='笔记本表';

-- ----------------------------
-- 6. 笔记
-- status: draft 草稿 / published 已发布
-- ----------------------------
CREATE TABLE IF NOT EXISTS `note` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`      BIGINT       NOT NULL COMMENT '归属用户',
  `notebook_id`  BIGINT       DEFAULT NULL COMMENT '所属笔记本，允许为空',
  `title`        VARCHAR(200) NOT NULL COMMENT '标题',
  `content`      TEXT         DEFAULT NULL COMMENT 'markdown 正文',
  `status`       VARCHAR(16)  NOT NULL DEFAULT 'draft' COMMENT '状态 draft/published',
  `publish_time` DATETIME     DEFAULT NULL COMMENT '发布时间',
  `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`      INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_note_user` (`user_id`),
  KEY `idx_note_book` (`notebook_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='笔记表';

-- ----------------------------
-- 7. 笔记-标签关联
-- ----------------------------
CREATE TABLE IF NOT EXISTS `note_tag` (
  `id`      BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `note_id` BIGINT NOT NULL COMMENT '笔记ID',
  `tag_id`  BIGINT NOT NULL COMMENT '标签ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_note_tag` (`note_id`, `tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='笔记标签关联表';

-- ----------------------------
-- 8. 目标
-- status: doing 进行中 / done 已完成 / archived 已归档
-- ----------------------------
CREATE TABLE IF NOT EXISTS `goal` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`      BIGINT       NOT NULL COMMENT '归属用户',
  `name`         VARCHAR(100) NOT NULL COMMENT '目标名称',
  `description`  VARCHAR(500) DEFAULT NULL COMMENT '目标说明',
  `theme_color`  VARCHAR(16)  NOT NULL DEFAULT '#5B8C7B' COMMENT '主题色',
  `deadline`     DATE         NOT NULL COMMENT '截止日期，倒计时按这个算',
  `status`       VARCHAR(16)  NOT NULL DEFAULT 'doing' COMMENT '状态',
  `finish_time`  DATETIME     DEFAULT NULL COMMENT '完成时间',
  `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`      INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_goal_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='目标表';

-- ----------------------------
-- 9. 里程碑（目标倒推拆出来的中间节点）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `milestone` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `goal_id`     BIGINT       NOT NULL COMMENT '所属目标',
  `user_id`     BIGINT       NOT NULL COMMENT '归属用户，方便做权限隔离',
  `name`        VARCHAR(100) NOT NULL COMMENT '里程碑名称',
  `plan_date`   DATE         DEFAULT NULL COMMENT '计划完成日期',
  `done`        INT          NOT NULL DEFAULT 0 COMMENT '是否达成 0/1',
  `done_time`   DATETIME     DEFAULT NULL COMMENT '达成时间',
  `sort_no`     INT          NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_milestone_goal` (`goal_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='目标里程碑表';

-- ----------------------------
-- 10. 待办
-- priority: high / medium / low
-- ----------------------------
CREATE TABLE IF NOT EXISTS `todo` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`      BIGINT       NOT NULL COMMENT '归属用户',
  `goal_id`      BIGINT       DEFAULT NULL COMMENT '关联目标，可为空',
  `milestone_id` BIGINT       DEFAULT NULL COMMENT '关联里程碑，可为空',
  `title`        VARCHAR(200) NOT NULL COMMENT '待办标题',
  `description`  VARCHAR(500) DEFAULT NULL COMMENT '补充说明',
  `priority`     VARCHAR(8)   NOT NULL DEFAULT 'medium' COMMENT '优先级',
  `deadline`     DATETIME     DEFAULT NULL COMMENT '截止时间',
  `done`         INT          NOT NULL DEFAULT 0 COMMENT '是否完成 0/1',
  `done_time`    DATETIME     DEFAULT NULL COMMENT '完成时间',
  `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`      INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_todo_user_done` (`user_id`, `done`),
  KEY `idx_todo_deadline` (`deadline`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='待办表';

-- ----------------------------
-- 11. 徽章字典
-- rule_type: growth_total 累计成长值 / streak_days 连续记录天数 / goal_done 完成目标数 / record_count 记录条数
-- ----------------------------
CREATE TABLE IF NOT EXISTS `badge_dict` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `code`        VARCHAR(32) NOT NULL COMMENT '徽章编码',
  `name`        VARCHAR(64) NOT NULL COMMENT '徽章名称',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '解锁说明',
  `icon`        VARCHAR(32)  DEFAULT NULL COMMENT '图标标识，前端自己映射',
  `rule_type`   VARCHAR(32) NOT NULL COMMENT '判定规则类型',
  `threshold`   INT         NOT NULL COMMENT '阈值',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_badge_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='徽章字典表';

-- ----------------------------
-- 12. 用户已获徽章
-- ----------------------------
CREATE TABLE IF NOT EXISTS `user_badge` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT      NOT NULL COMMENT '用户ID',
  `badge_code`  VARCHAR(32) NOT NULL COMMENT '徽章编码',
  `achieve_time` DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '获得时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_badge` (`user_id`, `badge_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户徽章表';
