package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import com.itheima.grader.parser.DocumentModel;
import com.itheima.grader.parser.ParagraphModel;
import com.itheima.grader.parser.TableModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 字数与内容检查器，一个类服务四条规则，靠 params 分派：
 *
 * <ul>
 *   <li>{@code minWords}：正文字数是否达标</li>
 *   <li>{@code maxConsecutiveBlank}：正文里连续空行是否过多</li>
 *   <li>{@code forbidden}：有没有残留“（填写姓名）”这类占位符</li>
 *   <li>{@code requiredWords}：需求 / 设计 / 测试 / 总结这些关键内容在不在</li>
 * </ul>
 *
 * <p>占位符必须“独立出现”才算，不能简单 contains：真实报告里有一句
 * “通过统一的 readXXX 函数做输入校验”，虽然含 XXX，但它是函数名。
 * 按 contains 判会把它报成 ERROR，学生一看就知道系统在瞎判。
 */
@Component
public class ContentChecker extends AbstractChecker {

    @Override
    public String type() {
        return "content";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        if (ctx.getParams().containsKey("minWords")) {
            return wordCount(ctx);
        }
        if (ctx.getParams().containsKey("maxConsecutiveBlank")) {
            return blankLines(ctx);
        }
        if (ctx.getParams().containsKey("forbidden")) {
            return placeholders(ctx);
        }
        if (ctx.getParams().containsKey("requiredWords")) {
            return requiredWords(ctx);
        }
        return new ArrayList<>();
    }

    /** 字数：只报一条，把“实际多少字、还差多少”说清楚 */
    private List<RuleResult> wordCount(RuleContext ctx) {
        int min = ctx.integer("minWords", 6000);
        int actual = ctx.getDoc().wordCount();

        List<RuleResult> out = new ArrayList<>();
        if (actual < min) {
            out.add(RuleResult.fail(ctx.getDefinition(), "全文",
                    actual + " 字", min + " 字"));
        }
        return out;
    }

    /**
     * 连续空行。封面用空行把内容顶下去是常规排版，所以只查正文区；
     * 连续个数超过上限才报，位置写成区间（第 12~14 段），学生一眼能找到。
     */
    private List<RuleResult> blankLines(RuleContext ctx) {
        DocumentModel doc = ctx.getDoc();
        int maxBlank = ctx.integer("maxConsecutiveBlank", 1);
        int maxReports = ctx.integer("maxReports", 3);
        List<ParagraphModel> ps = doc.getParagraphs();
        int start = bodyStart(doc);

        List<RuleResult> out = new ArrayList<>();
        int total = 0;
        int runStart = -1;
        for (int i = start; i < ps.size(); i++) {
            if (ps.get(i).isBlank()) {
                if (runStart < 0) {
                    runStart = i;
                }
                continue;
            }
            total += reportBlankRun(out, ctx, runStart, i - 1, maxBlank, maxReports);
            runStart = -1;
        }
        // 文末那一串空行
        total += reportBlankRun(out, ctx, runStart, ps.size() - 1, maxBlank, maxReports);

        addSummary(out, ctx, total, maxReports, "最多连续 " + maxBlank + " 个空行");
        return out;
    }

    private static int reportBlankRun(List<RuleResult> out, RuleContext ctx,
                                      int from, int to, int maxBlank, int maxReports) {
        if (from < 0) {
            return 0;
        }
        int count = to - from + 1;
        if (count <= maxBlank) {
            return 0;
        }
        addCapped(out, ctx, "第 " + (from + 1) + "~" + (to + 1) + " 段",
                count + " 个连续空行", "最多 " + maxBlank + " 个", maxReports);
        return 1;
    }

    /** 占位符：每个残留段落报一条，命中多段时收敛 */
    private List<RuleResult> placeholders(RuleContext ctx) {
        Object v = ctx.getParams().get("forbidden");
        if (!(v instanceof List<?> tokens) || tokens.isEmpty()) {
            return new ArrayList<>();
        }
        int maxReports = ctx.integer("maxReports", 5);

        List<RuleResult> out = new ArrayList<>();
        int total = 0;
        for (ParagraphModel p : ctx.getDoc().getParagraphs()) {
            if (p.isBlank()) {
                continue;
            }
            List<String> hits = hitsOf(p.getText(), tokens);
            if (hits.isEmpty()) {
                continue;
            }
            total++;
            addCapped(out, ctx, p.location(), String.join("、", hits), "填写真实内容", maxReports);
        }

        // 封面表格里的“（填写学号）”“（填写教师）”也是没填完的占位符，不能漏
        for (TableModel t : ctx.getDoc().getTables()) {
            if (t.getCells() == null) {
                continue;
            }
            for (int r = 0; r < t.getCells().size(); r++) {
                List<String> row = t.getCells().get(r);
                for (int c = 0; c < row.size(); c++) {
                    String cell = row.get(c);
                    if (cell == null || cell.isBlank()) {
                        continue;
                    }
                    List<String> hits = hitsOf(cell, tokens);
                    if (hits.isEmpty()) {
                        continue;
                    }
                    total++;
                    addCapped(out, ctx,
                            t.location() + " 第 " + (r + 1) + " 行第 " + (c + 1) + " 列",
                            String.join("、", hits), "填写真实内容", maxReports);
                }
            }
        }
        addSummary(out, ctx, total, maxReports, "填写真实内容");
        return out;
    }

    /** 一段文字里命中了哪些占位符 */
    private static List<String> hitsOf(String text, List<?> tokens) {
        List<String> hits = new ArrayList<>();
        for (Object o : tokens) {
            String token = String.valueOf(o).trim();
            if (!token.isEmpty() && occursStandalone(text, token)) {
                hits.add(token);
            }
        }
        return hits;
    }

    /** 关键内容：缺哪几个合并成一条，不逐词刷屏 */
    private List<RuleResult> requiredWords(RuleContext ctx) {
        Object v = ctx.getParams().get("requiredWords");
        if (!(v instanceof List<?> words) || words.isEmpty()) {
            return new ArrayList<>();
        }
        String text = ctx.getDoc().getFullText() == null ? "" : ctx.getDoc().getFullText();

        List<String> missing = new ArrayList<>();
        for (Object o : words) {
            String word = String.valueOf(o).trim();
            if (!word.isEmpty() && !text.contains(word)) {
                missing.add(word);
            }
        }

        List<RuleResult> out = new ArrayList<>();
        if (!missing.isEmpty()) {
            out.add(RuleResult.fail(ctx.getDefinition(), "全文",
                    String.join("、", missing),
                    String.join("、", words.stream().map(String::valueOf).toList())));
        }
        return out;
    }

    /**
     * token 是否“独立”出现。
     *
     * <p>纯英文占位符（TODO / XXX）前后紧贴字母数字时不算——readXXX、TODOList
     * 是标识符的一部分，不是没填完的占位符。中文占位符（（填写姓名））直接判。
     */
    private static boolean occursStandalone(String text, String token) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        boolean ascii = token.chars().allMatch(c -> c < 128);
        int from = 0;
        while (true) {
            int i = text.indexOf(token, from);
            if (i < 0) {
                return false;
            }
            if (!ascii) {
                return true;
            }
            int end = i + token.length();
            boolean leftOk = i == 0 || !isAsciiWord(text.charAt(i - 1));
            boolean rightOk = end >= text.length() || !isAsciiWord(text.charAt(end));
            if (leftOk && rightOk) {
                return true;
            }
            from = end;
        }
    }

    private static boolean isAsciiWord(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                || (c >= '0' && c <= '9') || c == '_';
    }
}
