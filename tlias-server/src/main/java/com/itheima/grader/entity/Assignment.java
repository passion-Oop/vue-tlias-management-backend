package com.itheima.grader.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 作业批次：一次布置 = 一个 assignment，下面挂 N 份 report。
 *
 * <p>为什么要有这一层：老师看的是"这次作业全班怎么样"，
 * 不是"某个学生怎么样"。没有批次就没法做学情统计。
 */
@Data
public class Assignment {

    private Long id;

    /** 作业标题，如"软件工程课程设计报告" */
    private String title;

    /** 课程名 */
    private String courseName;

    /** 班级 id */
    private Long clazzId;

    /** 用哪套规则，对应 rules.yaml 的 ruleset；留空用默认 */
    private String ruleset;

    private LocalDateTime deadline;

    private LocalDateTime createTime;
}
