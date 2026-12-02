package com.itheima.grader.entity;

import lombok.Data;

/**
 * 一条命中的规则。这张表是"能定位"的落点——
 * 学生打开报告看到的不是"格式不规范"，而是"第 12 段 字号 16pt，应为 18pt"。
 */
@Data
public class RuleHit {

    private Long id;

    private Long reportId;

    private String ruleId;

    private String ruleName;

    /** ERROR / WARN / INFO */
    private String level;

    /** 位置，如"第 12 段""第 3 个表格" */
    private String location;

    /** 实际值 */
    private String actual;

    /** 期望值 */
    private String expected;

    private String message;

    private String suggestion;
}
