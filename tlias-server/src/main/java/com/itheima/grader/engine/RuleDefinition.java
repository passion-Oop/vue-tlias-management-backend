package com.itheima.grader.engine;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 一条规则的定义，对应 rules.yaml 里的一个节点。
 *
 * <p>为什么规则要外置：换一门课（论文格式完全不同）只改 YAML，代码一行不动。
 * 这是"可复制"的技术基础。
 */
@Data
public class RuleDefinition {

    /** 唯一 id，如 H1_STYLE */
    private String id;

    /** 中文名，如"一级标题格式" */
    private String name;

    /** 用哪个检查器，如 heading / font / indent */
    private String checker;

    /** 检查器参数，如 {level: 1, size: 18, font: 黑体} */
    private Map<String, Object> params = new HashMap<>();

    /** ERROR / WARN / INFO */
    private RuleLevel level = RuleLevel.ERROR;

    /** 权重，1–5，影响扣分比例 */
    private Integer weight = 3;

    /** 命中时给学生看的话，支持 {index} {actual} {expected} 占位符 */
    private String message;

    /** 怎么改 */
    private String suggestion;

    /** 依据（写进材料的"规范出处"，评委会问"凭什么是这样"） */
    private String basis;
}
