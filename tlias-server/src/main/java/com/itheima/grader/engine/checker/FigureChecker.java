package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 图标题在图下方居中检查器。
 *
 * <p>TODO 贺拓境：找以'图'开头的段落，检查其 align 是否为 center、上一段是否为图片段
 */
@Component
public class FigureChecker extends AbstractChecker {

    @Override
    public String type() {
        return "figure";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        List<RuleResult> out = new ArrayList<>();
        // TODO 按上面的说明实现判定，命中时：
        //   out.add(RuleResult.fail(ctx.getDefinition(), 位置, 实际值, 期望值));
        return out;
    }
}
