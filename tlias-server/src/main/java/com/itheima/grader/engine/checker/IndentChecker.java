package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 首行缩进 2 字符检查器。
 *
 * <p>TODO 贺拓境：遍历正文段落，比较 firstLineIndentChars 是否接近 2.0（容差 0.2）
 */
@Component
public class IndentChecker extends AbstractChecker {

    @Override
    public String type() {
        return "indent";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        List<RuleResult> out = new ArrayList<>();
        // TODO 按上面的说明实现判定，命中时：
        //   out.add(RuleResult.fail(ctx.getDefinition(), 位置, 实际值, 期望值));
        return out;
    }
}
