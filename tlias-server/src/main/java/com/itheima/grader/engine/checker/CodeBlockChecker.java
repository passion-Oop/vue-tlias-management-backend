package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import com.itheima.grader.parser.DocumentModel;
import com.itheima.grader.parser.ParagraphModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 代码段格式检查器，一个类服务三条规则，靠 params 分派：
 *
 * <ul>
 *   <li>{@code fonts}：代码字体是否等宽（Consolas / Courier New…）</li>
 *   <li>{@code maxSize}：代码字号是否不超过五号</li>
 *   <li>{@code noIndent}：代码段有没有多余的首行缩进</li>
 * </ul>
 *
 * <p>代码段靠 {@link AbstractChecker#isCodeParagraph} 按文本特征识别，
 * 不靠字号——字号正是这里要判的东西。参考文献区（[1] 谭浩强…）也排除在外，
 * 它同样是五号宋体，混进来会被当成代码报字体错。
 */
@Component
public class CodeBlockChecker extends AbstractChecker {

    @Override
    public String type() {
        return "code";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        if (ctx.getParams().containsKey("fonts")) {
            return fontCheck(ctx);
        }
        if (ctx.getParams().containsKey("maxSize")) {
            return sizeCheck(ctx);
        }
        if (ctx.bool("noIndent", false)) {
            return indentCheck(ctx);
        }
        return new ArrayList<>();
    }

    /** 代码字体：真实报告 80 段代码全用宋体，逐段报一遍会刷屏，收敛后只留前几条 */
    private List<RuleResult> fontCheck(RuleContext ctx) {
        List<String> fonts = allowedFonts(ctx);
        int maxReports = ctx.integer("maxReports", 5);
        String expected = String.join(" / ", fonts);

        List<RuleResult> out = new ArrayList<>();
        int total = 0;
        for (ParagraphModel p : codeParagraphs(ctx)) {
            String font = p.getFontName();
            if (font != null && fonts.stream().anyMatch(font::contains)) {
                continue;
            }
            total++;
            addCapped(out, ctx, p.location(), font == null ? "未设置" : font, expected, maxReports);
        }
        addSummary(out, ctx, total, maxReports, expected);
        return out;
    }

    /** 代码字号：超过上限才报 */
    private List<RuleResult> sizeCheck(RuleContext ctx) {
        double maxSize = ctx.num("maxSize", 10.5);
        int maxReports = ctx.integer("maxReports", 5);

        List<RuleResult> out = new ArrayList<>();
        int total = 0;
        for (ParagraphModel p : codeParagraphs(ctx)) {
            if (p.getFontSize() == null || p.getFontSize() <= maxSize + 0.01) {
                continue;
            }
            total++;
            addCapped(out, ctx, p.location(),
                    fmt(p.getFontSize()) + "pt", "≤ " + fmt(maxSize) + "pt", maxReports);
        }
        addSummary(out, ctx, total, maxReports, "≤ " + fmt(maxSize) + "pt");
        return out;
    }

    /** 代码首行缩进：代码靠自身空格表达层级，段首再缩两格就错位了 */
    private List<RuleResult> indentCheck(RuleContext ctx) {
        int maxReports = ctx.integer("maxReports", 5);

        List<RuleResult> out = new ArrayList<>();
        int total = 0;
        for (ParagraphModel p : codeParagraphs(ctx)) {
            double indent = p.getFirstLineIndentChars() == null ? 0.0 : p.getFirstLineIndentChars();
            if (indent <= 0.5) {
                continue;
            }
            total++;
            addCapped(out, ctx, p.location(), fmt(indent) + " 字符缩进", "无首行缩进", maxReports);
        }
        addSummary(out, ctx, total, maxReports, "无首行缩进");
        return out;
    }

    /** 正文区、参考文献区之前的代码段 */
    private static List<ParagraphModel> codeParagraphs(RuleContext ctx) {
        DocumentModel doc = ctx.getDoc();
        int start = bodyStart(doc);
        int refStart = referenceStart(doc);

        List<ParagraphModel> out = new ArrayList<>();
        for (ParagraphModel p : doc.getParagraphs()) {
            if (p.getIndex() < start || p.getIndex() >= refStart) {
                continue;
            }
            if (isCodeParagraph(p)) {
                out.add(p);
            }
        }
        return out;
    }

    /** rules.yaml 里的允许字体列表，配漏了退回两个最常见的等宽字体 */
    private static List<String> allowedFonts(RuleContext ctx) {
        List<String> fonts = new ArrayList<>();
        Object v = ctx.getParams().get("fonts");
        if (v instanceof List<?> list) {
            for (Object o : list) {
                String f = String.valueOf(o).trim();
                if (!f.isEmpty()) {
                    fonts.add(f);
                }
            }
        }
        if (fonts.isEmpty()) {
            fonts.add("Consolas");
            fonts.add("Courier New");
        }
        return fonts;
    }
}
