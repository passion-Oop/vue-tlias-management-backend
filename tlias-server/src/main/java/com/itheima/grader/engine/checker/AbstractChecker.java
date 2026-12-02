package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;

import java.util.List;

/**
 * 检查器基类。一个检查器负责一类判定，可被多条规则复用。
 *
 * <p>比如 HeadingChecker 一套逻辑，rules.yaml 里配 3 条（一级/二级/三级），
 * 只是 params 的 level 不同——这就是"配置驱动"。
 */
public abstract class AbstractChecker {

    /** 检查器类型名，必须与 rules.yaml 里的 checker 字段一致 */
    public abstract String type();

    /** 执行判定 */
    public abstract List<RuleResult> check(RuleContext ctx);
}
