package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 章节完整性检查器。
 *
 * <p>TODO 贺拓境：检查一级标题是否连续、是否缺章（如从 2 直接跳到 4）
 */
@Component
public class StructureChecker extends AbstractChecker {

    @Override
    public String type() {
        return "structure";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        List<RuleResult> out = new ArrayList<>();
        // TODO 按上面的说明实现判定，命中时：
        //   out.add(RuleResult.fail(ctx.getDefinition(), 位置, 实际值, 期望值));
        return out;
    }
}
