package com.itheima.grader.entity;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 一份学生报告。status 是前端轮询的核心字段。
 *
 * <p>状态机：待评(0) → 评分中(1) → 已完成(2) / 失败(3)。
 * 失败必须保留原因（errorMsg），否则"为什么没出分"永远查不出来。
 */
@Data
@Builder
public class Report {

    public static final String STATUS_WAIT = "0";
    public static final String STATUS_RUNNING = "1";
    public static final String STATUS_DONE = "2";
    public static final String STATUS_FAIL = "3";

    private Long id;

    private Long assignmentId;

    private String studentName;

    private String studentNo;

    /** 原始文件名 */
    private String fileName;

    /** 落盘路径 */
    private String filePath;

    private Long fileSize;

    /** 0/1/2/3，见上面的常量 */
    private String status;

    private Double totalScore;

    /** 格式分（硬规则） */
    private Double formatScore;

    /** 内容分（AI） */
    private Double contentScore;

    private Double innovationScore;
    private Double logicScore;

    /** AI 一句话总评 */
    private String aiComment;

    private String errorMsg;

    private LocalDateTime createTime;

    private LocalDateTime scoreTime;
}
