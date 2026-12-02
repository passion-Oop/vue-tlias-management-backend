-- ============================================================
-- report-grader 用的 4 张表（并入 tlias 库，不动原有表）
-- 执行：mysql -uroot -p tlias < grader-schema.sql
--
-- 说明：
--   * 班级直接复用 tlias.clazz（字段 name/room/begin_date/end_date/master_id/subject）
--   * 教师直接复用 tlias.emp，所以这里没有 clazz 和 user 表
-- ============================================================

USE tlias;

-- 作业批次
CREATE TABLE IF NOT EXISTS assignment (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    title       VARCHAR(128) NOT NULL,
    course_name VARCHAR(128),
    clazz_id    INT COMMENT '关联 tlias.clazz.id',
    ruleset     VARCHAR(64) DEFAULT 'default',
    deadline    DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_clazz (clazz_id)
) COMMENT '作业批次';

-- 学生报告（status: 0待评 1评分中 2已完成 3失败）
CREATE TABLE IF NOT EXISTS report (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    assignment_id    BIGINT NOT NULL,
    student_name     VARCHAR(64),
    student_no       VARCHAR(32),
    file_name        VARCHAR(255),
    file_path        VARCHAR(512),
    file_size        BIGINT,
    status           CHAR(1) DEFAULT '0',
    total_score      DECIMAL(5,2),
    format_score     DECIMAL(5,2),
    content_score    DECIMAL(5,2),
    innovation_score DECIMAL(5,2),
    logic_score      DECIMAL(5,2),
    ai_comment       VARCHAR(512),
    error_msg        VARCHAR(512),
    create_time      DATETIME DEFAULT CURRENT_TIMESTAMP,
    score_time       DATETIME,
    KEY idx_assignment (assignment_id),
    KEY idx_status (status)
) COMMENT '学生报告';

-- 命中的规则明细
CREATE TABLE IF NOT EXISTS rule_hit (
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    report_id  BIGINT NOT NULL,
    rule_id    VARCHAR(64) NOT NULL,
    rule_name  VARCHAR(128),
    level      VARCHAR(16),
    location   VARCHAR(128),
    actual     VARCHAR(255),
    expected   VARCHAR(255),
    message    VARCHAR(512),
    suggestion VARCHAR(512),
    KEY idx_report (report_id),
    KEY idx_rule (rule_id)
) COMMENT '命中规则明细';

-- 规则定义快照（运行时以 rules.yaml 为准）
CREATE TABLE IF NOT EXISTS rule_def (
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_id    VARCHAR(64) NOT NULL UNIQUE,
    rule_name  VARCHAR(128),
    checker    VARCHAR(64),
    level      VARCHAR(16),
    weight     INT,
    message    VARCHAR(512),
    suggestion VARCHAR(512),
    basis      VARCHAR(255),
    enabled    TINYINT DEFAULT 1
) COMMENT '规则定义快照';

-- 演示数据：用 tlias 里已有的班级 id=1
INSERT INTO assignment (title, course_name, clazz_id, ruleset)
SELECT '面向对象程序设计 课程设计报告', '面向对象程序设计C++', id, 'default'
FROM clazz ORDER BY id LIMIT 1;
