package com.itheima.grader.engine;

import lombok.Data;

/**
 * 一条规则的判定结果。注意它带 <b>location</b>——
 * "第 12 段，实际 16pt，应为 18pt"这句话比"标题字号不对"强一百倍。
 */
@Data
public class RuleResult {

    private String ruleId;
    private String ruleName;
    private RuleLevel level;

    /** 是否通过 */
    private boolean passed;

    /** 位置描述，如"第 12 段""第 3 个表格" */
    private String location;

    /** 实际值（给学生的证据） */
    private String actual;

    /** 期望值 */
    private String expected;

    /** 提示语（已填好占位符） */
    private String message;

    /** 修改建议 */
    private String suggestion;

    public static RuleResult pass(RuleDefinition def) {
        RuleResult r = new RuleResult();
        r.setRuleId(def.getId());
        r.setRuleName(def.getName());
        r.setLevel(def.getLevel());
        r.setPassed(true);
        return r;
    }

    public static RuleResult fail(RuleDefinition def, String location,
                                  String actual, String expected) {
        RuleResult r = new RuleResult();
        r.setRuleId(def.getId());
        r.setRuleName(def.getName());
        r.setLevel(def.getLevel());
        r.setPassed(false);
        r.setLocation(location);
        r.setActual(actual);
        r.setExpected(expected);
        r.setMessage(fill(def.getMessage(), location, actual, expected));
        r.setSuggestion(def.getSuggestion());
        return r;
    }

    /** 把 {index}/{actual}/{expected} 占位符替换掉 */
    private static String fill(String tpl, String loc, String actual, String expected) {
        if (tpl == null) {
            return "";
        }
        return tpl.replace("{index}", loc == null ? "" : loc)
                .replace("{actual}", actual == null ? "" : actual)
                .replace("{expected}", expected == null ? "" : expected);
    }
}
