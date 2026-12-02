package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 代码段格式检查器。
 *
 * <p>TODO 贺拓境：检查字号 ≤10.5pt 的段落，字体是否为等宽（Consolas/Courier）
 */
@Component
public class CodeBlockChecker extends AbstractChecker {

    @Override
    public String type() {
        return "code";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        List<RuleResult> out = new ArrayList<>();
        // TODO 按上面的说明实现判定，命中时：
        //   out.add(RuleResult.fail(ctx.getDefinition(), 位置, 实际值, 期望值));
        return out;
    }
}
