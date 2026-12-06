package com.itheima.grader.vo;

import com.itheima.grader.engine.RuleLevel;
import lombok.Builder;
import lombok.Data;

/**
 * 规则清单出参。前端拿它渲染"本次检查了以下 30 条"，
 * 这比任何文案都能证明"规则是可配置的"。
 */
@Data
@Builder
public class RuleVO {

    private String id;

    private String name;

    private String checker;

    private RuleLevel level;

    private Integer weight;

    private String message;

    private String suggestion;

    private String basis;
}
