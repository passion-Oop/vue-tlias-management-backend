package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import com.itheima.grader.parser.DocumentModel;
import com.itheima.grader.parser.ParagraphModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 参考文献 GB/T 7714 检查器，一个类服务三条规则，靠 params 分派：
 *
 * <ul>
 *   <li>{@code startWithBracket}：每条以 [1] 开头，且条数不少于 minCount</li>
 *   <li>{@code halfWidthPunct}：逗号、句号、冒号用半角</li>
 *   <li>{@code hanging}：悬挂缩进（解析层还没读 w:ind@hanging，暂不判）</li>
 * </ul>
 *
 * <p>“参考文献”区的定位：从标题段到文末，遇到“致谢/附录”就停。
 * 注意任务书里的“参考资料：”带冒号，不算章节标题，不然会把任务书里的两条当文献。
 */
@Component
public class ReferenceChecker extends AbstractChecker {

    /** [1] 或全角 ［1］ */
    private static final Pattern BRACKET =
            Pattern.compile("^\\s*[\\[［]\\s*\\d+\\s*[\\]］]");

    private static final String HALF_WIDTH_EXPECT = "半角 , . : ;";
    private static final String FULL_WIDTH_PUNCT = "，。：；";

    @Override
    public String type() {
        return "reference";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        List<ParagraphModel> refs = references(ctx.getDoc());

        if (refs.isEmpty()) {
            List<RuleResult> out = new ArrayList<>();
            if (ctx.getParams().containsKey("startWithBracket")) {
                out.add(RuleResult.fail(ctx.getDefinition(), "全文",
                        "未找到参考文献章节", "单独设“参考文献”一节"));
            }
            return out;
        }

        if (ctx.getParams().containsKey("startWithBracket")) {
            return format(ctx, refs);
        }
        if (ctx.bool("halfWidthPunct", false)) {
            return halfWidth(ctx, refs);
        }
        if (ctx.getParams().containsKey("hanging")) {
            return hanging(ctx, refs);
        }
        return new ArrayList<>();
    }

    /** 取“参考文献”标题之后、成绩评定 / 致谢 / 附录之前的非空段落 */
    private static List<ParagraphModel> references(DocumentModel doc) {
        int start = referenceStart(doc);
        if (start == Integer.MAX_VALUE) {
            return List.of();
        }

        List<ParagraphModel> refs = new ArrayList<>();
        for (ParagraphModel p : doc.getParagraphs()) {
            if (p.getIndex() <= start || p.isBlank()) {
                continue;
            }
            String t = compact(p.getText());
            // 真实报告在参考文献后面还有成绩评定表，不算文献，遇到就停
            if (t.startsWith("致谢") || t.startsWith("附录")
                    || t.contains("成绩评定") || t.startsWith("指导教师")) {
                break;
            }
            refs.add(p);
        }
        return refs;
    }

    /** 格式：条数达标 + 每条以 [n] 开头 */
    private List<RuleResult> format(RuleContext ctx, List<ParagraphModel> refs) {
        int minCount = ctx.integer("minCount", 3);
        int maxReports = ctx.integer("maxReports", 5);

        List<RuleResult> out = new ArrayList<>();
        if (refs.size() < minCount) {
            out.add(RuleResult.fail(ctx.getDefinition(), "全文",
                    refs.size() + " 条", "不少于 " + minCount + " 条"));
        }

        int total = 0;
        for (ParagraphModel p : refs) {
            String text = p.getText() == null ? "" : p.getText().trim();
            if (BRACKET.matcher(text).find()) {
                continue;
            }
            total++;
            addCapped(out, ctx, p.location(), cut(text), "以 [1] 开头", maxReports);
        }
        addSummary(out, ctx, total, maxReports, "以 [1] 开头");
        return out;
    }

    /** 标点：参考文献里出现中文全角标点就报 */
    private List<RuleResult> halfWidth(RuleContext ctx, List<ParagraphModel> refs) {
        int maxReports = ctx.integer("maxReports", 5);

        List<RuleResult> out = new ArrayList<>();
        int total = 0;
        for (ParagraphModel p : refs) {
            String text = p.getText() == null ? "" : p.getText();
            String bad = firstFullWidth(text);
            if (bad == null) {
                continue;
            }
            total++;
            addCapped(out, ctx, p.location(), "含全角 " + bad, HALF_WIDTH_EXPECT, maxReports);
        }
        addSummary(out, ctx, total, maxReports, HALF_WIDTH_EXPECT);
        return out;
    }

    /**
     * 悬挂缩进：参考文献要求“首行顶格、第二行起缩进 2 字符”。
     *
     * <p>容差放到半个字符：Word 里设“2 字符”存的是 twips，按不同字号回算常见 2.3 左右，
     * 卡 0.2 会把“明明设了”的学生判成没设。字号拿不到的段落折算不出字符数，直接跳过。
     */
    private List<RuleResult> hanging(RuleContext ctx, List<ParagraphModel> refs) {
        double expect = ctx.num("hanging", 2);
        double tolerance = ctx.num("tolerance", 0.5);
        int maxReports = ctx.integer("maxReports", 5);

        List<RuleResult> out = new ArrayList<>();
        int total = 0;
        for (ParagraphModel p : refs) {
            Double actual = p.getHangingIndentChars();
            if (actual == null) {
                if (p.getFontSize() == null) {
                    continue;   // 字号未知，无法折算字符数
                }
                total++;
                addCapped(out, ctx, p.location(), "未设置", fmt(expect) + " 字符", maxReports);
                continue;
            }
            if (Math.abs(actual - expect) <= tolerance) {
                continue;
            }
            total++;
            addCapped(out, ctx, p.location(), fmt(actual) + " 字符", fmt(expect) + " 字符", maxReports);
        }
        addSummary(out, ctx, total, maxReports, fmt(expect) + " 字符");
        return out;
    }

    private static String firstFullWidth(String text) {
        for (char ch : FULL_WIDTH_PUNCT.toCharArray()) {
            if (text.indexOf(ch) >= 0) {
                return String.valueOf(ch);
            }
        }
        return null;
    }

    private static String cut(String s) {
        return s.length() > 20 ? s.substring(0, 20) + "…" : s;
    }
}
