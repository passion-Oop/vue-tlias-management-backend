package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import com.itheima.grader.parser.DocumentModel;
import com.itheima.grader.parser.ParagraphModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 图相关检查器，一个类服务三条规则，靠 params 分派：
 *
 * <ul>
 *   <li>{@code min}：图数量够不够</li>
 *   <li>{@code continuous}：图序按章连续（图2.1、图2.2…）</li>
 *   <li>{@code align}：图题居中、小四宋体、1.25 倍行距</li>
 * </ul>
 *
 * <p>“图题在图下方”这一项暂时判不了：ParagraphModel 没有“这一段里有图”的标记，
 * 只能判图题是否居中。要判位置得让解析层把图片所在段落索引记下来。
 */
@Component
public class FigureChecker extends AbstractChecker {

    /** 图题：图 2.1 / 图2-1 / 图1 */
    private static final Pattern CAPTION =
            Pattern.compile("^\\s*图\\s*(\\d+)(?:\\s*[.\\-－]\\s*(\\d+))?");

    @Override
    public String type() {
        return "figure";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        DocumentModel doc = ctx.getDoc();
        List<RuleResult> out = new ArrayList<>();

        if (ctx.getParams().containsKey("min")) {
            int min = ctx.integer("min", 3);
            if (doc.getImageCount() < min) {
                out.add(RuleResult.fail(ctx.getDefinition(), "全文",
                        doc.getImageCount() + " 张", "不少于 " + min + " 张"));
            }
            return out;
        }

        List<ParagraphModel> captions = captions(doc, ctx.str("prefix", "图"));

        if (ctx.bool("continuous", false)) {
            return sequence(ctx, captions);
        }
        if (ctx.getParams().containsKey("align")) {
            return centered(ctx, captions);
        }
        return out;
    }

    /** 图题段落：以“图 + 编号”开头的段 */
    private static List<ParagraphModel> captions(DocumentModel doc, String prefix) {
        String re = "^\\s*" + Pattern.quote(prefix) + "\\s*\\d+";
        List<ParagraphModel> list = new ArrayList<>();
        for (ParagraphModel p : doc.getParagraphs()) {
            if (p.isBlank()) {
                continue;
            }
            if (p.getText().trim().matches(re + ".*")) {
                list.add(p);
            }
        }
        return list;
    }

    /** 图序连续：同一章内应为 1、2、3…，缺哪个报哪个 */
    private List<RuleResult> sequence(RuleContext ctx, List<ParagraphModel> captions) {
        Map<Integer, List<Integer>> byChapter = new TreeMap<>();
        for (ParagraphModel p : captions) {
            Matcher m = CAPTION.matcher(p.getText());
            if (!m.find() || m.group(2) == null) {
                continue;   // 没带章号的（图1）不参与按章连续性判断
            }
            byChapter.computeIfAbsent(Integer.parseInt(m.group(1)), k -> new ArrayList<>())
                    .add(Integer.parseInt(m.group(2)));
        }

        List<RuleResult> out = new ArrayList<>();
        byChapter.forEach((chapter, numbers) -> {
            int max = Collections.max(numbers);
            for (int i = 1; i <= max; i++) {
                if (!numbers.contains(i)) {
                    out.add(RuleResult.fail(ctx.getDefinition(),
                            "第 " + chapter + " 章的图序",
                            "缺少 图" + chapter + "." + i,
                            "按 1、2、3… 连续编号"));
                }
            }
        });
        return out;
    }

    /** 图题格式：居中、小四宋体、1.25 倍行距 */
    private List<RuleResult> centered(RuleContext ctx, List<ParagraphModel> captions) {
        double expectSize = ctx.num("size", 12);
        String expectFont = ctx.str("font", "宋体");
        String expectAlign = ctx.str("align", "center");
        Double expectSpacing = ctx.getParams().containsKey("lineSpacing")
                ? ctx.num("lineSpacing", 1.25) : null;
        int maxReports = ctx.integer("maxReports", 5);

        List<RuleResult> out = new ArrayList<>();
        int total = 0;
        for (ParagraphModel p : captions) {
            List<String> problems = captionProblems(p, expectSize, expectFont, expectAlign, expectSpacing);
            if (problems.isEmpty()) {
                continue;
            }
            total++;
            addCapped(out, ctx, p.location(), String.join("、", problems),
                    "小四(12磅)宋体、居中、1.25倍行距", maxReports);
        }
        addSummary(out, ctx, total, maxReports, "小四宋体居中");
        return out;
    }
}
