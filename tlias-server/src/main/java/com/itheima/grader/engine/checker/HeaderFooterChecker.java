package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 页眉内容检查器。
 *
 * <p>TODO 贺拓境：检查 headerFooter.headerBlank()、headerText 是否含项目名、页脚是否有页码
 */
@Component
public class HeaderFooterChecker extends AbstractChecker {

    @Override
    public String type() {
        return "header";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        List<RuleResult> out = new ArrayList<>();
        // TODO 按上面的说明实现判定，命中时：
        //   out.add(RuleResult.fail(ctx.getDefinition(), 位置, 实际值, 期望值));
        return out;
    }
}
