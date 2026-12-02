package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 1.25 倍行距检查器。
 *
 * <p>TODO 贺拓境：比较 lineSpacing 是否接近 1.25；固定值行距的跳过并记 WARN
 */
@Component
public class SpacingChecker extends AbstractChecker {

    @Override
    public String type() {
        return "spacing";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        List<RuleResult> out = new ArrayList<>();
        // TODO 按上面的说明实现判定，命中时：
        //   out.add(RuleResult.fail(ctx.getDefinition(), 位置, 实际值, 期望值));
        return out;
    }
}
