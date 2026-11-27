-- =====================================================================
-- 基于微信小程序的学生体测成绩统计与运动指导系统
-- 建表脚本 fitness_schema.sql
-- 数据库：fitness_db  字符集：utf8mb4  引擎：InnoDB
-- 说明：全部表物理删除，无 deleted 字段（执行书第 3 章硬约束）
-- =====================================================================

CREATE DATABASE IF NOT EXISTS fitness_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE fitness_db;
SET NAMES utf8mb4;

-- 先删除旧表，保证脚本可重复执行（无外键依赖，删除顺序无关）
DROP TABLE IF EXISTS t_clock_record;
DROP TABLE IF EXISTS t_fitness_record;
DROP TABLE IF EXISTS t_action_plan;
DROP TABLE IF EXISTS t_admin;
DROP TABLE IF EXISTS t_student;

-- ---------------------------------------------------------------------
-- 1. 学生表
-- ---------------------------------------------------------------------
CREATE TABLE t_student
(
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    student_no  VARCHAR(20)  NOT NULL COMMENT '学号',
    name        VARCHAR(30)  NOT NULL COMMENT '姓名',
    gender      TINYINT      NOT NULL COMMENT '性别：1 男 2 女',
    grade       VARCHAR(10)  NOT NULL COMMENT '年级：大一~大四',
    class_name  VARCHAR(50)  NOT NULL COMMENT '班级',
    college     VARCHAR(50)  DEFAULT NULL COMMENT '学院',
    openid      VARCHAR(64)  DEFAULT NULL COMMENT '微信 openid，未绑定为空',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
    status      TINYINT      DEFAULT 1 COMMENT '状态：1 正常 0 停用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_no (student_no),
    UNIQUE KEY uk_openid (openid)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='学生表';

-- ---------------------------------------------------------------------
-- 2. 教师表（不区分 ADMIN / TEACHER）
-- ---------------------------------------------------------------------
CREATE TABLE t_admin
(
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(30)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 密文',
    real_name   VARCHAR(30)  NOT NULL COMMENT '姓名',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    status      TINYINT      DEFAULT 1 COMMENT '状态：1 正常 0 停用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='教师表';

-- ---------------------------------------------------------------------
-- 3. 体测成绩表
-- 快照字段 grade / class_name / college：仅在成绩录入时从 t_student 冗余写入，
-- 此后不再变更；修改学生信息时禁止回溯更新。
-- ---------------------------------------------------------------------
CREATE TABLE t_fitness_record
(
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    student_id       BIGINT       NOT NULL COMMENT '学生ID',
    student_no       VARCHAR(20)  DEFAULT NULL COMMENT '学号（冗余）',
    school_year      VARCHAR(20)  NOT NULL COMMENT '学年，如 2025-2026',
    semester         TINYINT      NOT NULL COMMENT '学期：1 / 2',
    test_date        DATE         DEFAULT NULL COMMENT '测试日期',
    grade            VARCHAR(10)  DEFAULT NULL COMMENT '年级快照（录入时写入，此后不变）',
    class_name       VARCHAR(50)  DEFAULT NULL COMMENT '班级快照（录入时写入，此后不变）',
    college          VARCHAR(50)  DEFAULT NULL COMMENT '学院快照（录入时写入，此后不变）',
    gender           TINYINT      DEFAULT NULL COMMENT '性别（冗余）',
    height           DECIMAL(5, 1) DEFAULT NULL COMMENT '身高 cm',
    weight           DECIMAL(5, 1) DEFAULT NULL COMMENT '体重 kg',
    bmi              DECIMAL(4, 2) DEFAULT NULL COMMENT 'BMI，存库保留 2 位',
    vital_capacity   INT          DEFAULT NULL COMMENT '肺活量 ml',
    vital_score      INT          DEFAULT NULL COMMENT '肺活量得分',
    run_50m          DECIMAL(4, 1) DEFAULT NULL COMMENT '50米跑（秒）',
    run50_score      INT          DEFAULT NULL COMMENT '50米跑得分',
    standing_jump    INT          DEFAULT NULL COMMENT '立定跳远 cm',
    jump_score       INT          DEFAULT NULL COMMENT '立定跳远得分',
    sit_reach        DECIMAL(4, 1) DEFAULT NULL COMMENT '坐位体前屈 cm',
    sit_reach_score  INT          DEFAULT NULL COMMENT '坐位体前屈得分',
    strength_value   INT          DEFAULT NULL COMMENT '力量（男引体向上 / 女仰卧起坐）',
    strength_score   INT          DEFAULT NULL COMMENT '力量得分',
    endurance_run    VARCHAR(8)   DEFAULT NULL COMMENT '耐力跑 mm:ss',
    endurance_seconds INT         DEFAULT NULL COMMENT '耐力跑总秒数',
    endurance_score  INT          DEFAULT NULL COMMENT '耐力跑得分',
    bmi_score        INT          DEFAULT NULL COMMENT 'BMI 得分',
    total_score      DECIMAL(5, 1) DEFAULT NULL COMMENT '总分（保留 1 位）',
    grade_level      VARCHAR(10)  DEFAULT NULL COMMENT '等级：优秀/良好/及格/不及格',
    recorder_id      BIGINT       DEFAULT NULL COMMENT '录入教师ID',
    create_time      DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_year_sem (student_id, school_year, semester),
    KEY idx_class (school_year, class_name),
    KEY idx_grade (school_year, grade)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='体测成绩表';

-- ---------------------------------------------------------------------
-- 4. 运动方案表
-- ---------------------------------------------------------------------
CREATE TABLE t_action_plan
(
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    title        VARCHAR(100) NOT NULL COMMENT '方案标题',
    target_tag   VARCHAR(30)  NOT NULL COMMENT 'BMI/肺活量/50米/立定跳远/坐位体前屈/力量/耐力/综合',
    gender       VARCHAR(10)  DEFAULT 'ALL' COMMENT '适用性别：MALE/FEMALE/ALL',
    min_score    INT          DEFAULT 0 COMMENT '适用单项分数下限',
    max_score    INT          DEFAULT 100 COMMENT '适用单项分数上限',
    weekly_plan  JSON         NOT NULL COMMENT '周计划 JSON',
    intensity    VARCHAR(20)  DEFAULT NULL COMMENT '强度：低/中/高',
    duration_min INT          DEFAULT NULL COMMENT '单次建议时长（分钟）',
    tips         VARCHAR(500) DEFAULT NULL COMMENT '注意事项',
    status       TINYINT      DEFAULT 1 COMMENT '状态：1 启用 0 停用',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_tag_gender (target_tag, gender, status)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='运动方案表';

-- ---------------------------------------------------------------------
-- 5. 打卡记录表
-- ---------------------------------------------------------------------
CREATE TABLE t_clock_record
(
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    student_id  BIGINT       NOT NULL COMMENT '学生ID',
    plan_id     BIGINT       NOT NULL COMMENT '方案ID',
    clock_date  DATE         NOT NULL COMMENT '打卡日期',
    duration    INT          DEFAULT NULL COMMENT '运动时长（分钟）',
    feeling     TINYINT      DEFAULT NULL COMMENT '感受：1 轻松 2 适中 3 吃力',
    content     VARCHAR(255) DEFAULT NULL COMMENT '打卡内容',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_plan_date (student_id, plan_id, clock_date),
    KEY idx_student_date (student_id, clock_date)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='打卡记录表';
