-- =============================================================
-- 高校社团活动报名管理系统 · 数据库初始化脚本
-- 适用版本：MySQL 8.0+
-- 字符集：utf8mb4  存储引擎：InnoDB
-- 用法：mysql -uroot -p < db/schema.sql
-- 说明：脚本可重复执行（全部使用 CREATE TABLE IF NOT EXISTS），不会清空已有数据
-- =============================================================

CREATE DATABASE IF NOT EXISTS `club_signup`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE `club_signup`;

-- -------------------------------------------------------------
-- 1. 系统用户表（学生 / 社团负责人 / 管理员 三类角色共用一张表）
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(50)     NOT NULL COMMENT '登录账号（学号或工号）',
    `password`    VARCHAR(100)    NOT NULL COMMENT 'BCrypt 加密后的密码',
    `real_name`   VARCHAR(50)     NOT NULL COMMENT '真实姓名',
    `student_no`  VARCHAR(30)              DEFAULT NULL COMMENT '学号/工号',
    `gender`      TINYINT         NOT NULL DEFAULT 0 COMMENT '性别：0未知 1男 2女',
    `phone`       VARCHAR(20)              DEFAULT NULL COMMENT '手机号',
    `email`       VARCHAR(100)             DEFAULT NULL COMMENT '邮箱',
    `college`     VARCHAR(100)             DEFAULT NULL COMMENT '学院',
    `major`       VARCHAR(100)             DEFAULT NULL COMMENT '专业',
    `class_name`  VARCHAR(50)              DEFAULT NULL COMMENT '班级',
    `avatar`      VARCHAR(255)             DEFAULT NULL COMMENT '头像地址',
    `role`        VARCHAR(20)     NOT NULL DEFAULT 'STUDENT' COMMENT '角色：STUDENT学生 PRESIDENT社长 ADMIN管理员',
    `club_id`     BIGINT UNSIGNED          DEFAULT NULL COMMENT '所属社团ID（社长专用）',
    `status`      TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1正常 0禁用',
    `deleted`     TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    `create_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`),
    KEY `idx_user_role` (`role`),
    KEY `idx_user_club` (`club_id`),
    KEY `idx_user_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统用户表';

-- -------------------------------------------------------------
-- 2. 社团表
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `club` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '社团ID',
    `name`           VARCHAR(100)    NOT NULL COMMENT '社团名称',
    `logo`           VARCHAR(255)             DEFAULT NULL COMMENT '社团Logo',
    `category`       VARCHAR(50)              DEFAULT NULL COMMENT '社团类别：学术人文/体育运动/文艺兴趣/志愿公益/科技创新',
    `intro`          VARCHAR(1000)            DEFAULT NULL COMMENT '社团简介',
    `president_id`   BIGINT UNSIGNED          DEFAULT NULL COMMENT '社长用户ID',
    `president_name` VARCHAR(50)              DEFAULT NULL COMMENT '社长姓名（冗余字段，便于列表展示）',
    `member_count`   INT             NOT NULL DEFAULT 0 COMMENT '社团成员数',
    `status`         TINYINT         NOT NULL DEFAULT 0 COMMENT '状态：0待审核 1已通过 2已驳回',
    `reject_reason`  VARCHAR(255)             DEFAULT NULL COMMENT '驳回原因',
    `deleted`        TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    `create_time`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_club_name` (`name`),
    KEY `idx_club_status` (`status`),
    KEY `idx_club_president` (`president_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '社团信息表';

-- -------------------------------------------------------------
-- 3. 社团活动表
--    报名名额采用“计数字段 + 条件更新”实现原子扣减，杜绝超报
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `club_activity` (
    `id`                   BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '活动ID',
    `club_id`              BIGINT UNSIGNED NOT NULL COMMENT '所属社团ID',
    `title`                VARCHAR(120)    NOT NULL COMMENT '活动标题',
    `cover`                VARCHAR(255)             DEFAULT NULL COMMENT '活动封面',
    `content`              TEXT                     DEFAULT NULL COMMENT '活动详情',
    `location`             VARCHAR(150)             DEFAULT NULL COMMENT '活动地点',
    `start_time`           DATETIME                 DEFAULT NULL COMMENT '活动开始时间',
    `end_time`             DATETIME                 DEFAULT NULL COMMENT '活动结束时间',
    `signup_start_time`    DATETIME                 DEFAULT NULL COMMENT '报名开始时间',
    `signup_end_time`      DATETIME                 DEFAULT NULL COMMENT '报名截止时间',
    `max_participants`     INT             NOT NULL DEFAULT 0 COMMENT '报名人数上限（0表示不限）',
    `current_participants` INT             NOT NULL DEFAULT 0 COMMENT '当前已报名人数',
    `need_audit`           TINYINT         NOT NULL DEFAULT 0 COMMENT '报名是否需要审核：0否 1是',
    `checkin_start_time`   DATETIME                 DEFAULT NULL COMMENT '签到开始时间（为空表示未开启签到）',
    `checkin_end_time`     DATETIME                 DEFAULT NULL COMMENT '签到截止时间（为空表示未开启签到）',
    `status`               TINYINT         NOT NULL DEFAULT 0 COMMENT '状态：0草稿 1待审核 2已发布(报名中) 3进行中 4已结束 5已下架 6已驳回',
    `reject_reason`        VARCHAR(255)             DEFAULT NULL COMMENT '驳回原因',
    `creator_id`           BIGINT UNSIGNED          DEFAULT NULL COMMENT '创建人（社长）用户ID',
    `deleted`              TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    `create_time`          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_activity_club_status` (`club_id`, `status`),
    KEY `idx_activity_signup_time` (`signup_start_time`, `signup_end_time`),
    KEY `idx_activity_start_time` (`start_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '社团活动表';

-- -------------------------------------------------------------
-- 4. 活动报名表
--    uk_signup_activity_user 唯一索引：数据库层面兜底防止同一用户重复报名
--    注意：本表不使用逻辑删除，唯一索引对所有状态的记录生效，
--          取消后再次报名必须复用原记录（UPDATE），不能新增（INSERT 会撞索引）
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `activity_signup` (
    `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '报名ID',
    `activity_id`   BIGINT UNSIGNED NOT NULL COMMENT '活动ID',
    `user_id`       BIGINT UNSIGNED NOT NULL COMMENT '报名用户ID',
    `status`        TINYINT         NOT NULL DEFAULT 0 COMMENT '状态：0待审核 1已通过 2已取消 3已签到 4已驳回',
    `apply_remark`  VARCHAR(255)             DEFAULT NULL COMMENT '报名备注',
    `audit_remark`  VARCHAR(255)             DEFAULT NULL COMMENT '审核意见',
    `audit_time`    DATETIME                 DEFAULT NULL COMMENT '审核时间',
    `sign_time`     DATETIME                 DEFAULT NULL COMMENT '签到时间',
    `create_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    `update_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_signup_activity_user` (`activity_id`, `user_id`),
    KEY `idx_signup_activity_status` (`activity_id`, `status`),
    KEY `idx_signup_user` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '活动报名记录表';

-- -------------------------------------------------------------
-- 5. 公告表
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `notice` (
    `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `title`          VARCHAR(150)    NOT NULL COMMENT '公告标题',
    `content`        TEXT                     DEFAULT NULL COMMENT '公告内容',
    `publisher_id`   BIGINT UNSIGNED          DEFAULT NULL COMMENT '发布人用户ID',
    `publisher_name` VARCHAR(50)              DEFAULT NULL COMMENT '发布人姓名',
    `target_role`    VARCHAR(20)     NOT NULL DEFAULT 'ALL' COMMENT '可见范围：ALL全部 STUDENT学生 PRESIDENT社长',
    `status`         TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1已发布 0已下线',
    `deleted`        TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    `create_time`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    `update_time`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_notice_status` (`status`),
    KEY `idx_notice_create_time` (`create_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统公告表';

-- -------------------------------------------------------------
-- 6. 系统配置表（键值对）
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `sys_config` (
    `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    `config_key`   VARCHAR(100)    NOT NULL COMMENT '配置键',
    `config_value` VARCHAR(500)             DEFAULT NULL COMMENT '配置值',
    `remark`       VARCHAR(255)             DEFAULT NULL COMMENT '配置说明',
    `update_time`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统配置表';

-- -------------------------------------------------------------
-- 7. 增量升级：签到时间窗字段
--    CREATE TABLE IF NOT EXISTS 不会给「已存在」的旧表补字段，
--    因此这里用 information_schema 判断后执行 ALTER，脚本可重复执行。
--    新建库执行本脚本时字段已存在，这两段会直接跳过。
-- -------------------------------------------------------------
SET @ddl_checkin_start = (
    SELECT IF(
        COUNT(*) = 0,
        'ALTER TABLE `club_activity` ADD COLUMN `checkin_start_time` DATETIME DEFAULT NULL COMMENT ''签到开始时间（为空表示未开启签到）'' AFTER `need_audit`',
        'SELECT 1'
    )
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'club_signup' AND TABLE_NAME = 'club_activity' AND COLUMN_NAME = 'checkin_start_time'
);
PREPARE stmt_checkin_start FROM @ddl_checkin_start;
EXECUTE stmt_checkin_start;
DEALLOCATE PREPARE stmt_checkin_start;

SET @ddl_checkin_end = (
    SELECT IF(
        COUNT(*) = 0,
        'ALTER TABLE `club_activity` ADD COLUMN `checkin_end_time` DATETIME DEFAULT NULL COMMENT ''签到截止时间（为空表示未开启签到）'' AFTER `checkin_start_time`',
        'SELECT 1'
    )
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'club_signup' AND TABLE_NAME = 'club_activity' AND COLUMN_NAME = 'checkin_end_time'
);
PREPARE stmt_checkin_end FROM @ddl_checkin_end;
EXECUTE stmt_checkin_end;
DEALLOCATE PREPARE stmt_checkin_end;
