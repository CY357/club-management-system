-- =============================================================
-- 高校社团活动报名管理系统 · 系统配置模块（管理员端）
-- 执行顺序：schema.sql -> data.sql -> 本脚本（可重复执行，全部幂等）
--
-- 内容：
--   1. sys_config 表升级（补齐 config_name / config_group / description / create_time / deleted）
--   2. sys_config_log 操作日志表（记录操作人、修改项、修改前后值、IP）
--   3. 4 个配置分组的初始配置数据（INSERT IGNORE，按 config_key 幂等）
--
-- 说明：旧库中已有的 sys_config 只有 config_key / config_value / remark / update_time，
--       因此这里用 information_schema 判断后 ALTER，新库执行本脚本同样安全。
-- =============================================================

USE `club_signup`;

-- -------------------------------------------------------------
-- 1. sys_config 建表（新库直接创建为完整结构）
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `sys_config` (
    `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    `config_key`   VARCHAR(100)    NOT NULL COMMENT '配置键（唯一）',
    `config_value` VARCHAR(500)             DEFAULT NULL COMMENT '配置值',
    `config_name`  VARCHAR(100)    NOT NULL DEFAULT '' COMMENT '配置名称',
    `config_group` VARCHAR(50)     NOT NULL DEFAULT 'system' COMMENT '配置分组：system基础参数/signup报名规则/security安全策略/upload文件上传',
    `description`  VARCHAR(255)             DEFAULT NULL COMMENT '配置说明',
    `create_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`      TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`),
    KEY `idx_config_group` (`config_group`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统配置表';

-- -------------------------------------------------------------
-- 2. 旧库增量升级：逐列判断后 ALTER（可重复执行）
-- -------------------------------------------------------------
SET @ddl_config_name = (
    SELECT IF(COUNT(*) = 0,
              'ALTER TABLE `sys_config` ADD COLUMN `config_name` VARCHAR(100) NOT NULL DEFAULT '''' COMMENT ''配置名称'' AFTER `config_value`',
              'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'club_signup' AND TABLE_NAME = 'sys_config' AND COLUMN_NAME = 'config_name'
);
PREPARE stmt_config_name FROM @ddl_config_name;
EXECUTE stmt_config_name;
DEALLOCATE PREPARE stmt_config_name;

SET @ddl_config_group = (
    SELECT IF(COUNT(*) = 0,
              'ALTER TABLE `sys_config` ADD COLUMN `config_group` VARCHAR(50) NOT NULL DEFAULT ''system'' COMMENT ''配置分组'' AFTER `config_name`',
              'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'club_signup' AND TABLE_NAME = 'sys_config' AND COLUMN_NAME = 'config_group'
);
PREPARE stmt_config_group FROM @ddl_config_group;
EXECUTE stmt_config_group;
DEALLOCATE PREPARE stmt_config_group;

SET @ddl_description = (
    SELECT IF(COUNT(*) = 0,
              'ALTER TABLE `sys_config` ADD COLUMN `description` VARCHAR(255) DEFAULT NULL COMMENT ''配置说明'' AFTER `config_group`',
              'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'club_signup' AND TABLE_NAME = 'sys_config' AND COLUMN_NAME = 'description'
);
PREPARE stmt_description FROM @ddl_description;
EXECUTE stmt_description;
DEALLOCATE PREPARE stmt_description;

SET @ddl_create_time = (
    SELECT IF(COUNT(*) = 0,
              'ALTER TABLE `sys_config` ADD COLUMN `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''创建时间'' AFTER `description`',
              'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'club_signup' AND TABLE_NAME = 'sys_config' AND COLUMN_NAME = 'create_time'
);
PREPARE stmt_create_time FROM @ddl_create_time;
EXECUTE stmt_create_time;
DEALLOCATE PREPARE stmt_create_time;

SET @ddl_deleted = (
    SELECT IF(COUNT(*) = 0,
              'ALTER TABLE `sys_config` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT ''逻辑删除：0未删除 1已删除'' AFTER `update_time`',
              'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'club_signup' AND TABLE_NAME = 'sys_config' AND COLUMN_NAME = 'deleted'
);
PREPARE stmt_deleted FROM @ddl_deleted;
EXECUTE stmt_deleted;
DEALLOCATE PREPARE stmt_deleted;

-- 旧数据迁移：把原 remark 说明搬运到 description（只补空值，不覆盖人工修改）
UPDATE `sys_config`
SET `description` = `remark`
WHERE `description` IS NULL
  AND `remark` IS NOT NULL;

-- 分组索引（重复执行会因已存在而报错，用判断规避）
SET @ddl_group_index = (
    SELECT IF(COUNT(*) = 0,
              'ALTER TABLE `sys_config` ADD INDEX `idx_config_group` (`config_group`)',
              'SELECT 1')
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = 'club_signup' AND TABLE_NAME = 'sys_config' AND INDEX_NAME = 'idx_config_group'
);
PREPARE stmt_group_index FROM @ddl_group_index;
EXECUTE stmt_group_index;
DEALLOCATE PREPARE stmt_group_index;

-- -------------------------------------------------------------
-- 3. 配置修改操作日志表（记录操作人、修改项、修改前后值、IP）
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `sys_config_log` (
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `config_key`    VARCHAR(100)    NOT NULL COMMENT '配置键',
    `config_name`   VARCHAR(100)             DEFAULT NULL COMMENT '配置名称',
    `old_value`     VARCHAR(500)             DEFAULT NULL COMMENT '修改前的值',
    `new_value`     VARCHAR(500)             DEFAULT NULL COMMENT '修改后的值',
    `operator_id`   BIGINT UNSIGNED          DEFAULT NULL COMMENT '操作人ID',
    `operator_name` VARCHAR(50)              DEFAULT NULL COMMENT '操作人姓名',
    `ip`            VARCHAR(64)              DEFAULT NULL COMMENT '操作来源IP',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_log_config_key` (`config_key`),
    KEY `idx_log_create_time` (`create_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统配置变更日志';

-- -------------------------------------------------------------
-- 4. 初始配置数据
--    分组：system 基础系统参数 / signup 报名业务规则
--          security 安全策略   / upload 文件上传配置
-- -------------------------------------------------------------
INSERT IGNORE INTO `sys_config`
    (`config_key`, `config_value`, `config_name`, `config_group`, `description`)
VALUES
-- (1) 基础系统参数
('system.name',                   '高校社团活动报名管理系统', '系统名称',         'system',   '登录页与浏览器标题展示的系统名称'),
('system.school',                 '示范大学',                 '学校名称',         'system',   '学校名称，展示在页脚与工作台'),
('system.footer.icp',             '京ICP备2024000000号',      '页脚备案信息',     'system',   '页面页脚展示的备案号或版权信息'),
('system.academic.year',          '2025-2026',                '当前学年',         'system',   '格式 yyyy-yyyy，用于统计与活动归档'),
('system.academic.term',          '秋',                       '当前学期',         'system',   '取值为 春 / 秋'),
('system.register.enabled',       '1',                        '学生自主注册开关', 'system',   '1开启 0关闭；关闭后学生无法自助注册，需管理员导入'),
('system.activity.audit.enabled', '1',                        '活动全局审核开关', 'system',   '1开启 0关闭；关闭后社长提交的活动无需管理员审核直接发布'),
('system.maintenance.mode',       '0',                        '系统维护模式',     'system',   '1开启 0关闭；开启后仅管理员可登录，普通用户无法登录'),

-- (2) 报名业务规则
('signup.advance.days',           '7',                        '最早可提前报名天数',   'signup', '活动开始前多少天开放报名，0 表示不限制'),
('signup.cancel.deadline.hours',  '24',                       '取消报名截止阈值(小时)', 'signup', '活动开始前多少小时内禁止取消报名'),
('signup.max.concurrent',         '5',                        '同时可报名活动上限',   'signup', '单个用户同一时期最多可报名的活动数量，0 表示不限制'),
('signup.checkin.duration.minutes', '60',                     '签到有效时长(分钟)',   'signup', '活动开始后多少分钟内允许签到'),
('signup.late.threshold.minutes', '15',                       '迟到判定阈值(分钟)',   'signup', '签到时间晚于活动开始该分钟数即判定为迟到'),
('signup.waitlist.enabled',       '0',                        '候补报名开关',         'signup', '1开启 0关闭；开启后名额已满可加入候补队列'),

-- (3) 安全策略
('security.password.min.length',      '6',                    '密码最小长度',         'security', '学生注册与修改密码时的最小长度，范围 6-32'),
('security.password.require.digit',   '1',                    '密码必须含数字',       'security', '1强制 0不强制'),
('security.password.require.special', '0',                    '密码必须含特殊字符',   'security', '1强制 0不强制，强制时需包含 !@#$%^&* 等字符'),
('security.login.fail.lock.count',    '5',                    '连续登录失败锁定次数', 'security', '连续失败达到该次数后锁定账号，范围 3-10'),
('security.login.lock.minutes',       '30',                   '账号自动解锁时长(分钟)', 'security', '锁定后等待多少分钟自动解锁，范围 1-1440'),
('security.jwt.expire.hours',         '12',                   'JWT 访问令牌有效期(小时)', 'security', '令牌过期后需重新登录，范围 1-72'),
('security.signup.rate.limit',        '30',                   '报名接口限流阈值(次/分钟)', 'security', '单用户每分钟最多提交报名请求次数，范围 1-120'),

-- (4) 文件上传配置
('upload.image.max.size.mb',  '5',                    '图片最大体积(MB)',   'upload', '活动封面、社团 Logo 单文件大小上限，范围 1-20'),
('upload.image.allow.types',  'jpg,jpeg,png,gif,webp', '允许的图片格式',   'upload', '英文逗号分隔的扩展名列表，不区分大小写'),
('upload.path.prefix',        '/uploads/activity',     '文件存储路径前缀',   'upload', '上传文件的服务器存储目录前缀');

-- -------------------------------------------------------------
-- 5. 旧库历史配置项归位
--    data.sql 早期写入的配置项没有 config_name / config_group，
--    ALTER 后统一落到默认组 system 且名称为空，这里按 key 补齐分组与名称。
--    只在 config_name 为空时更新，不覆盖管理员后续维护的名称。
-- -------------------------------------------------------------
UPDATE `sys_config`
SET `config_group` = 'signup',
    `config_name`  = '取消报名截止阈值(小时)',
    `description`  = IF(`description` IS NULL OR `description` = '', '活动开始前多少小时内禁止取消报名', `description`)
WHERE `config_key` = 'signup.cancel.deadline.hours'
  AND (`config_name` = '' OR `config_name` IS NULL);

UPDATE `sys_config`
SET `config_group` = 'signup',
    `config_name`  = '活动默认报名上限',
    `description`  = IF(`description` IS NULL OR `description` = '', '新建活动时默认的报名人数上限，0 表示不限', `description`)
WHERE `config_key` = 'signup.default.max';

UPDATE `sys_config`
SET `config_group` = 'signup',
    `config_name`  = '报名默认需审核',
    `description`  = IF(`description` IS NULL OR `description` = '', '新建活动时默认是否需要社长审核报名', `description`)
WHERE `config_key` = 'signup.need.audit';

UPDATE `sys_config`
SET `config_group` = 'system',
    `config_name`  = '单次导出最大行数',
    `description`  = IF(`description` IS NULL OR `description` = '', '报名名单单次导出的 Excel 最大行数', `description`)
WHERE `config_key` = 'export.excel.max.rows';

UPDATE `sys_config`
SET `config_group` = 'system',
    `config_name`  = '首页公告展示开关',
    `description`  = IF(`description` IS NULL OR `description` = '', '1 展示 0 隐藏首页公告栏', `description`)
WHERE `config_key` = 'notice.home.enabled';

-- -------------------------------------------------------------
-- 6. 校验（可手工执行查看结果）
-- -------------------------------------------------------------
-- SELECT config_group, COUNT(*) FROM sys_config WHERE deleted = 0 GROUP BY config_group;
-- 期望：system 11 项、signup 9 项、security 7 项、upload 3 项（含历史配置项）
