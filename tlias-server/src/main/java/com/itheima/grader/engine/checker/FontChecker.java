package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import com.itheima.grader.parser.DocumentModel;
import com.itheima.grader.parser.ParagraphModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 正文字体检查器：字号 + 字体。
 *
 * <p>跳过空行、标题、代码段——只查“正文”。正文起点用 {@link #bodyStart}，
 * 它认“目录”也会退回第一个一级标题；只认大纲级别的话，真实报告
 * （整篇手打格式、一个标题样式都不用）会一个段落都查不到。
 */
@Component
public class FontChecker extends AbstractChecker {

    @Override
    public String type() {
        return "font";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        DocumentModel doc = ctx.getDoc();
        double expectSize = ctx.num("size", 12);        // 小四
        String expectFont = ctx.str("font", "宋体");
        int maxReports = ctx.integer("maxReports", 5);
        int start = bodyStart(doc);
        int end = referenceStart(doc);   // 参考文献是五号，不按正文规则查

        List<RuleResult> out = new ArrayList<>();
        int total = 0;
        for (ParagraphModel p : doc.getParagraphs()) {
            if (p.getIndex() < start || p.getIndex() >= end
                    || p.isBlank() || p.getOutlineLevel() != null) {
                continue;
            }
            if (isCodeParagraph(p)) {
                continue;   // 代码段归 CodeBlockChecker 管
            }
            if (isCaption(p)) {
                continue;   // 图题/表题由 FigureChecker / TableChecker 单独查格式
            }
            // 字号先判：字号不对时字体往往也不对，报一遍就够了
            if (p.getFontSize() != null && Math.abs(p.getFontSize() - expectSize) > 0.01) {
                total++;
                addCapped(out, ctx, p.location(), fmt(p.getFontSize()) + "pt",
                        fmt(expectSize) + "pt", maxReports);
                continue;
            }
            String font = p.getFontName();
            if (font != null && !font.contains(expectFont) && !font.contains("Times")) {
                total++;
                addCapped(out, ctx, p.location(), font, expectFont, maxReports);
            }
        }
        addSummary(out, ctx, total, maxReports, fmt(expectSize) + "pt " + expectFont);
        return out;
    }
}
