package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 三线表检查器。
 *
 * <p>TODO 贺拓境：遍历 tables，检查上/下边框是否 0.75 磅、内部横线是否存在、表内字号是否五号
 */
@Component
public class TableChecker extends AbstractChecker {

    @Override
    public String type() {
        return "table";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        List<RuleResult> out = new ArrayList<>();
        // TODO 按上面的说明实现判定，命中时：
        //   out.add(RuleResult.fail(ctx.getDefinition(), 位置, 实际值, 期望值));
        return out;
    }
}
