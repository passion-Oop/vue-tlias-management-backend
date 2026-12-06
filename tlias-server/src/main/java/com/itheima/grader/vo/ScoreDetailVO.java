package com.itheima.grader.vo;

import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 详情页出参：分数 + 问题清单。
 *
 * <p>前端一屏就能讲完："68 分，7 个问题，第一条是第 12 段标题字号"。
 */
@Data
public class ScoreDetailVO {

    private Long reportId;

    private Double totalScore;
    private Double formatScore;
    private Double contentScore;
    private Double innovationScore;
    private Double logicScore;

    /** AI 总评 */
    private String aiComment;

    /** AI 是否可用；false 时前端要显示"本次仅按格式评分" */
    private Boolean aiAvailable = true;

    /** 问题清单，ERROR 在前 */
    private List<HitVO> hits = new ArrayList<>();

    /** 一条问题。字段与 RuleHit 对应，但独立成类，避免把实体漏给前端 */
    @Data
    public static class HitVO {
        private String ruleId;
        private String ruleName;
        private String level;
        private String location;
        private String actual;
        private String expected;
        private String message;
        private String suggestion;
    }
}
