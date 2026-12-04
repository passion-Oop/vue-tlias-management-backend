package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import com.itheima.grader.parser.DocumentModel;
import com.itheima.grader.parser.ParagraphModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 多倍行距检查器（模板要求 1.25 倍）。
 *
 * <p>lineSpacing 为 null 有三种可能：没设、固定值、最小值——解析层区分不了，
 * 也就不能断言“行距错了”。这类段落直接跳过，宁可少判也不误判。
 */
@Component
public class SpacingChecker extends AbstractChecker {

    @Override
    public String type() {
        return "spacing";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        DocumentModel doc = ctx.getDoc();
        double expect = ctx.num("multiple", 1.25);
        double tolerance = ctx.num("tolerance", 0.05);
        int maxReports = ctx.integer("maxReports", 5);
        int start = bodyStart(doc);
        int end = referenceStart(doc);

        List<RuleResult> out = new ArrayList<>();
        int total = 0;

        for (ParagraphModel p : doc.getParagraphs()) {
            if (p.getIndex() < start || p.getIndex() >= end
                    || p.isBlank() || p.getOutlineLevel() != null) {
                continue;
            }
            if (isCodeParagraph(p)) {
                continue;   // 代码单倍行距是对的，不按正文 1.25 倍查
            }
            if (isCaption(p)) {
                continue;   // 图题/表题行距常与正文不同
            }
            Double actual = p.getLineSpacing();
            if (actual == null || Math.abs(actual - expect) <= tolerance) {
                continue;
            }
            total++;
            addCapped(out, ctx, p.location(), fmt(actual) + " 倍", fmt(expect) + " 倍", maxReports);
        }
        addSummary(out, ctx, total, maxReports, fmt(expect) + " 倍");
        return out;
    }
}
