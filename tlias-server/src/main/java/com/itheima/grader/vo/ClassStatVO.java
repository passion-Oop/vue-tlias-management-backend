package com.itheima.grader.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 班级学情。<b>老师最关心的不是平均分，是"全班栽在哪"</b>——
 * 所以 topProblems 才是这一屏的主角。
 */
@Data
public class ClassStatVO {

    private Long clazzId;

    private String className;

    private Integer studentCount;

    /** 已完成份数 */
    private Integer scoredCount;

    private Double avgScore;

    /** 及格率 0–1 */
    private Double passRate;

    /** 分数分布：{"90以上":3, "80-89":8, ...}，用 LinkedHashMap 保序 */
    private Map<String, Integer> distribution = new LinkedHashMap<>();

    /** 高频问题 Top N */
    private List<ProblemVO> topProblems = new ArrayList<>();

    @Data
    public static class ProblemVO {
        private String ruleId;
        private String ruleName;
        private Integer count;
        /** 占比 0–1 */
        private Double ratio;
    }
}
