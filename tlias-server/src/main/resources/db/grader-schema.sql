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
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '批次ID，主键',
    title       VARCHAR(128) NOT NULL                   COMMENT '作业标题',
    course_name VARCHAR(128)                            COMMENT '课程名称',
    clazz_id    INT                                     COMMENT '班级ID，关联 tlias.clazz.id',
    ruleset     VARCHAR(64)  DEFAULT 'default'          COMMENT '规则集标识，默认 default',
    deadline    DATETIME                                COMMENT '截止时间',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP  COMMENT '创建时间',
    KEY idx_clazz (clazz_id)
) COMMENT '作业批次';

-- 学生报告（status: 0待评 1评分中 2已完成 3失败）
CREATE TABLE IF NOT EXISTS report (
    id               BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '报告ID，主键',
    assignment_id    BIGINT       NOT NULL                   COMMENT '作业批次ID，关联 assignment.id',
    student_name     VARCHAR(64)                             COMMENT '学生姓名',
    student_no       VARCHAR(32)                             COMMENT '学号',
    file_name        VARCHAR(255)                            COMMENT '原始文件名',
    file_path        VARCHAR(512)                            COMMENT '文件存储路径',
    file_size        BIGINT                                  COMMENT '文件大小（字节）',
    status           CHAR(1)      DEFAULT '0'                COMMENT '状态：0待评 1评分中 2已完成 3失败',
    total_score      DECIMAL(5,2)                            COMMENT '总分',
    format_score     DECIMAL(5,2)                            COMMENT '格式分（硬规则）',
    content_score    DECIMAL(5,2)                            COMMENT '内容分（AI）',
    innovation_score DECIMAL(5,2)                            COMMENT '创新分（AI）',
    logic_score      DECIMAL(5,2)                            COMMENT '逻辑分（AI）',
    ai_comment       VARCHAR(512)                            COMMENT 'AI 总评',
    error_msg        VARCHAR(512)                            COMMENT '失败原因',
    create_time      DATETIME     DEFAULT CURRENT_TIMESTAMP  COMMENT '创建时间',
    score_time       DATETIME                                COMMENT '评分完成时间',
    KEY idx_assignment (assignment_id),
    KEY idx_status (status)
) COMMENT '学生报告';

-- 命中的规则明细
CREATE TABLE IF NOT EXISTS rule_hit (
    id         BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '命中记录ID，主键',
    report_id  BIGINT       NOT NULL                   COMMENT '报告ID，关联 report.id',
    rule_id    VARCHAR(64)  NOT NULL                   COMMENT '规则ID，如 H1_FORMAT',
    rule_name  VARCHAR(128)                            COMMENT '规则名称',
    level      VARCHAR(16)                             COMMENT '问题等级：ERROR/WARN/INFO',
    location   VARCHAR(128)                            COMMENT '问题位置，如“第 12 段”',
    actual     VARCHAR(255)                            COMMENT '实际值',
    expected   VARCHAR(255)                            COMMENT '期望值',
    message    VARCHAR(512)                            COMMENT '问题描述',
    suggestion VARCHAR(512)                            COMMENT '修改建议',
    KEY idx_report (report_id),
    KEY idx_rule (rule_id)
) COMMENT '命中规则明细';

-- 规则定义快照（运行时以 rules.yaml 为准）
CREATE TABLE IF NOT EXISTS rule_def (
    id         BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '规则定义ID，主键',
    rule_id    VARCHAR(64)  NOT NULL UNIQUE            COMMENT '规则唯一标识，如 H1_FORMAT',
    rule_name  VARCHAR(128)                            COMMENT '规则名称',
    checker    VARCHAR(64)                             COMMENT '检查器类型（heading/font/table…）',
    level      VARCHAR(16)                             COMMENT '问题等级：ERROR/WARN/INFO',
    weight     INT                                     COMMENT '规则权重（1-5）',
    message    VARCHAR(512)                            COMMENT '问题提示模板',
    suggestion VARCHAR(512)                            COMMENT '修改建议',
    basis      VARCHAR(255)                            COMMENT '规则依据/出处',
    enabled    TINYINT      DEFAULT 1                  COMMENT '是否启用：1启用 0停用'
) COMMENT '规则定义快照';

-- 演示数据：用 tlias 里已有的班级 id=1
INSERT INTO assignment (title, course_name, clazz_id, ruleset)
SELECT '面向对象程序设计 课程设计报告', '面向对象程序设计C++', id, 'default'
FROM clazz ORDER BY id LIMIT 1;
