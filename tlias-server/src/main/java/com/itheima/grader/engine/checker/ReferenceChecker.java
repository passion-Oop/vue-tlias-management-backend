package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 参考文献 GB7714检查器。
 *
 * <p>TODO 贺拓境：找'参考文献'之后到文末的段落，检查是否以 [n] 开头、标点是否半角
 */
@Component
public class ReferenceChecker extends AbstractChecker {

    @Override
    public String type() {
        return "reference";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        List<RuleResult> out = new ArrayList<>();
        // TODO 按上面的说明实现判定，命中时：
        //   out.add(RuleResult.fail(ctx.getDefinition(), 位置, 实际值, 期望值));
        return out;
    }
}
