package com.itheima.grader.engine;

/**
 * 规则等级。分三级是为了"误报不删、只降级"——判得太死是这类系统的通病。
 */
public enum RuleLevel {

    /** 必错项：格式硬伤，扣分重 */
    ERROR("必错", 5),

    /** 建议项：不规范但不影响阅读 */
    WARN("建议", 2),

    /** 可选：加分项，比如"是否配了图表说明" */
    INFO("可选", 0.5);

    private final String label;
    private final double deduct;

    RuleLevel(String label, double deduct) {
        this.label = label;
        this.deduct = deduct;
    }

    public String getLabel() {
        return label;
    }

    /** 命中一条扣多少分 */
    public double getDeduct() {
        return deduct;
    }
}
