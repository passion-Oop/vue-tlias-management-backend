package com.itheima.grader.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 报告出参。<b>不要把 Report 实体直接返回给前端</b>——
 * filePath、errorMsg 这类字段不该出现在响应里。
 */
@Data
public class ReportVO {

    private Long id;

    private Long assignmentId;

    private String studentName;

    private String studentNo;

    private String fileName;

    /** 中文状态：待评 / 评分中 / 已完成 / 失败 */
    private String status;

    private Double totalScore;
    private Double formatScore;
    private Double contentScore;

    private LocalDateTime createTime;
    private LocalDateTime scoreTime;
}
