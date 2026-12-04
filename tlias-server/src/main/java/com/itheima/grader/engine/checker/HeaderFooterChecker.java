package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import com.itheima.grader.parser.HeaderFooterModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 页眉页脚检查器，一个类服务两条规则，靠 params 分派：
 *
 * <ul>
 *   <li>{@code exists} / {@code contains}：有没有页眉、页眉里有没有项目名</li>
 *   <li>{@code pageNumber}：页脚有没有页码域</li>
 * </ul>
 */
@Component
public class HeaderFooterChecker extends AbstractChecker {

    @Override
    public String type() {
        return "header";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        HeaderFooterModel hf = ctx.getDoc().getHeaderFooter();
        List<RuleResult> out = new ArrayList<>();

        if (ctx.getParams().containsKey("pageNumber")) {
            if (!hf.isHasPageNumber()) {
                out.add(RuleResult.fail(ctx.getDefinition(), "页脚", "无页码", "页脚居中页码"));
            }
            return out;
        }

        if (!ctx.bool("exists", true)) {
            return out;
        }

        String contains = ctx.str("contains", "");
        String expect = contains.isEmpty() ? "有页眉" : "页眉含“" + contains + "”";

        if (hf.headerBlank()) {
            out.add(RuleResult.fail(ctx.getDefinition(), "页眉", "页眉为空", expect));
            return out;
        }
        if (!contains.isEmpty() && !compact(hf.getHeaderText()).contains(compact(contains))) {
            out.add(RuleResult.fail(ctx.getDefinition(), "页眉", cut(hf.getHeaderText()), expect));
        }
        return out;
    }

    private static String cut(String s) {
        if (s == null) {
            return "";
        }
        String t = s.replace("\n", " ").trim();
        return t.length() > 20 ? t.substring(0, 20) + "…" : t;
    }
}
