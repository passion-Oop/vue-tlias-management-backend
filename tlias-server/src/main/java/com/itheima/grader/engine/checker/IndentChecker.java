package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import com.itheima.grader.parser.DocumentModel;
import com.itheima.grader.parser.ParagraphModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 首行缩进 2 字符检查器。
 *
 * <p>只查正文区：封面、任务书、目录本来就该顶格或居中，一起查全是误报。
 * 缩进值由解析层折算成“字符数”（twips ÷ 字号×20），这里直接比字符数。
 */
@Component
public class IndentChecker extends AbstractChecker {

    @Override
    public String type() {
        return "indent";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        DocumentModel doc = ctx.getDoc();
        double expect = ctx.num("chars", 2);
        double tolerance = ctx.num("tolerance", 0.2);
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
                continue;   // 代码段不缩进（靠自身空格表达层级）
            }
            if (isCaption(p)) {
                continue;   // 图题/表题居中、不缩进
            }
            // 没设缩进时解析层给 null，按 0 字符算
            double actual = p.getFirstLineIndentChars() == null ? 0.0 : p.getFirstLineIndentChars();
            if (Math.abs(actual - expect) <= tolerance) {
                continue;
            }
            total++;
            addCapped(out, ctx, p.location(), fmt(actual), fmt(expect), maxReports);
        }
        addSummary(out, ctx, total, maxReports, fmt(expect) + " 字符");
        return out;
    }
}
