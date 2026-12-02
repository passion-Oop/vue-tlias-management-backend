package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 字数与占位符检查器。
 *
 * <p>TODO 贺拓境：检查 wordCount 是否达标、全文是否残留'（填写姓名）'这类占位符
 */
@Component
public class ContentChecker extends AbstractChecker {

    @Override
    public String type() {
        return "content";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        List<RuleResult> out = new ArrayList<>();
        // TODO 按上面的说明实现判定，命中时：
        //   out.add(RuleResult.fail(ctx.getDefinition(), 位置, 实际值, 期望值));
        return out;
    }
}
