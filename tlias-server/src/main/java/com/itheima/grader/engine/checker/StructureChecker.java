package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import com.itheima.grader.parser.DocumentModel;
import com.itheima.grader.parser.ParagraphModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 章节结构检查器，一个类服务三条规则，靠 params 分派：
 *
 * <ul>
 *   <li>{@code continuous}：一级标题编号是否连续（1、2、3…，不能跳号）</li>
 *   <li>{@code headingSpace}：标题序号与标题名之间空两格</li>
 *   <li>{@code required}：必备章节是否齐全</li>
 * </ul>
 *
 * <p>前两条依赖大纲级别（Word 标题样式）。真实实训报告常常整篇手打格式、
 * 一个标题样式都不用，此时大纲级别为空，这两条字面上“无从判起”，
 * 直接返回空而不是瞎猜——否则会把目录里那一行当标题，报出一堆假错。
 */
@Component
public class StructureChecker extends AbstractChecker {

    /** 标题编号：1 / 1.2 / 第1章 */
    private static final Pattern NUMBER = Pattern.compile("^(\\d+(?:\\.\\d+)*)\\s*(.*)$");
    private static final Pattern CHAPTER = Pattern.compile("^第\\s*(\\d+)\\s*章");

    @Override
    public String type() {
        return "structure";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        DocumentModel doc = ctx.getDoc();

        if (ctx.getParams().containsKey("required")) {
            return required(ctx, doc);
        }
        if (ctx.getParams().containsKey("headingSpace")) {
            return headingSpace(ctx, doc);
        }
        if (ctx.bool("continuous", false)) {
            return chapterSequence(ctx, doc);
        }
        return new ArrayList<>();
    }

    /** 必备章节：按关键词在全文里找，缺哪个报哪个（合并成一条，不逐条刷屏） */
    private List<RuleResult> required(RuleContext ctx, DocumentModel doc) {
        Object v = ctx.getParams().get("required");
        if (!(v instanceof List<?> words) || words.isEmpty()) {
            return new ArrayList<>();
        }
        String text = doc.getFullText() == null ? "" : doc.getFullText();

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

    /** 一级标题编号连续：1、2、3…不能出现 2 之后直接 4 */
    private List<RuleResult> chapterSequence(RuleContext ctx, DocumentModel doc) {
        List<ParagraphModel> h1 = doc.headings(0);
        if (h1.isEmpty()) {
            return new ArrayList<>();
        }

        List<RuleResult> out = new ArrayList<>();
        int expect = 1;
        for (ParagraphModel p : h1) {
            String text = p.getText() == null ? "" : p.getText().trim();
            Integer number = chapterNumber(text);
            if (number == null) {
                continue;
            }
            if (number != expect) {
                out.add(RuleResult.fail(ctx.getDefinition(), p.location(),
                        "第 " + number + " 章", "第 " + expect + " 章"));
            }
            expect = number + 1;
        }
        return out;
    }

    /** 标题序号与标题名之间空两格 */
    private List<RuleResult> headingSpace(RuleContext ctx, DocumentModel doc) {
        int expect = ctx.integer("headingSpace", 2);
        int maxReports = ctx.integer("maxReports", 5);

        List<RuleResult> out = new ArrayList<>();
        int total = 0;
        for (int level = 0; level <= 3; level++) {
            for (ParagraphModel p : doc.headings(level)) {
                String text = p.getText() == null ? "" : p.getText();
                Matcher m = Pattern.compile("^(\\d+(?:\\.\\d+)*)(\\s+)(\\S.*)$").matcher(text.trim());
                if (!m.matches()) {
                    continue;
                }
                int spaces = m.group(2).replace("\t", "  ").length();
                if (spaces == expect) {
                    continue;
                }
                total++;
                addCapped(out, ctx, p.location(), "空 " + spaces + " 格", "空 " + expect + " 格", maxReports);
            }
        }
        addSummary(out, ctx, total, maxReports, "空 " + expect + " 格");
        return out;
    }

    /** 从标题文本里取章号：“3 测试” → 3，“第2章 设计” → 2 */
    private static Integer chapterNumber(String text) {
        Matcher c = CHAPTER.matcher(text);
        if (c.find()) {
            return Integer.parseInt(c.group(1));
        }
        Matcher m = NUMBER.matcher(text);
        if (m.matches() && !m.group(1).contains(".")) {
            return Integer.parseInt(m.group(1));
        }
        return null;
    }
}
