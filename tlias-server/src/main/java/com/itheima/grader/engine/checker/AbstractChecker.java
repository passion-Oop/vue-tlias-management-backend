package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import com.itheima.grader.parser.DocumentModel;
import com.itheima.grader.parser.ParagraphModel;

import java.util.ArrayList;
import java.util.List;

/**
 * 检查器基类。一个检查器负责一类判定，可被多条规则复用。
 *
 * <p>比如 HeadingChecker 一套逻辑，rules.yaml 里配 3 条（一级/二级/三级），
 * 只是 params 的 level 不同——这就是"配置驱动"。
 */
public abstract class AbstractChecker {

    /** 检查器类型名，必须与 rules.yaml 里的 checker 字段一致 */
    public abstract String type();

    /** 执行判定 */
    public abstract List<RuleResult> check(RuleContext ctx);

    /**
     * 明细上限：字号、对齐这类规则是逐段命中的，一份报告能命中上百条，
     * 全塞给前端看不完。超出时只留前 max 条，其余由 {@link #addSummary} 汇总。
     */
    protected static void addCapped(List<RuleResult> out, RuleContext ctx, String location,
                                    String actual, String expected, int max) {
        if (out.size() < max) {
            out.add(RuleResult.fail(ctx.getDefinition(), location, actual, expected));
        }
    }

    /** 超出上限时补一条汇总，告诉学生“还有多少处同样的错”，信息不丢但也不刷屏 */
    protected static void addSummary(List<RuleResult> out, RuleContext ctx,
                                     int total, int max, String expected) {
        if (total > max) {
            RuleResult r = RuleResult.fail(ctx.getDefinition(),
                    "全文共 " + total + " 处", "不合规", expected);
            r.setMessage("全文共 " + total + " 处不符合要求，此处只列出前 " + max + " 处");
            out.add(r);
        }
    }

    /**
     * 正文起点：跳过封面、任务书、目录。
     *
     * <p>真实实训报告普遍不设大纲级别（outlineLevel 全为 null），所以不能只靠标题找正文；
     * 优先找“目录”段，并用“编号 + 文字 + 页码”识别目录行，第一行不像目录的就是正文。
     * 找不到目录时退回第一个一级标题；再没有就从头开始。
     */
    protected static int bodyStart(DocumentModel doc) {
        List<ParagraphModel> ps = doc.getParagraphs();

        int toc = -1;
        for (ParagraphModel p : ps) {
            String t = compact(p.getText());
            if ("目录".equals(t) || "目次".equals(t)) {
                toc = p.getIndex();
                break;
            }
        }

        if (toc < 0) {
            for (ParagraphModel p : ps) {
                if (Integer.valueOf(0).equals(p.getOutlineLevel())) {
                    return p.getIndex();
                }
            }
            return 0;
        }

        int start = toc + 1;
        for (int i = toc + 1; i < ps.size(); i++) {
            String t = compact(ps.get(i).getText());
            if (t.isEmpty()) {
                start = i + 1;
                continue;
            }
            // 目录行：编号 + 标题 + 页码，如 “1  问题要求及任务描述  4”；
            // 无编号的“参考文献  18”“致谢  15”也很常见，按“短行 + 数字页码结尾”认
            boolean tocLine = t.matches("^\\d+(\\.\\d+)*\\s*\\S.*\\d+$")
                    || (t.length() <= 30 && t.matches("^\\S.*\\d{1,3}$"));
            if (!tocLine) {
                break;
            }
            start = i + 1;
        }
        return start;
    }

    /**
     * 参考文献区起点：正文里那个短短的“参考文献”标题，找到就返回它的段号。
     *
     * <p>只认正文里长度不超过 20 字、含“参考文献”的段落——正文里一句
     * “详见参考文献[1]”不能被当成标题，否则后面的代码段全被划进文献区。
     */
    protected static int referenceStart(DocumentModel doc) {
        int start = bodyStart(doc);
        for (ParagraphModel p : doc.getParagraphs()) {
            if (p.getIndex() < start) {
                continue;
            }
            String t = compact(p.getText());
            if (t.length() <= 20 && t.contains("参考文献")) {
                return p.getIndex();
            }
        }
        return Integer.MAX_VALUE;
    }

    /**
     * 是不是代码段。只看文本特征和等宽字体，<b>不看字号</b>——
     * 字号正是 CodeBlockChecker 要判的东西，拿它识别会绕成死循环。
     */
    protected static boolean isCodeParagraph(ParagraphModel p) {
        if (p.isBlank() || p.getOutlineLevel() != null) {
            return false;
        }
        String font = p.getFontName() == null ? "" : p.getFontName();
        if (font.contains("Consolas") || font.contains("Courier") || font.contains("Mono")) {
            return true;
        }
        String s = p.getText().strip();
        if (s.isEmpty()) {
            return false;
        }
        if (s.startsWith("//") || s.startsWith("/*") || s.startsWith("#include")
                || s.startsWith("#define") || s.startsWith("std::")
                || s.equals("{") || s.equals("}") || s.startsWith("} ")) {
            return true;
        }
        // 代码行大多以 { } 收尾，或带“语句结束符 + 括号/流输出/作用域符”；
        // 中文正文很少这样（中文标点是全角）
        if (s.length() > 150) {
            return false;
        }
        boolean brace = s.endsWith("{") || s.endsWith("}");
        boolean semi = s.indexOf(';') >= 0
                && (s.contains("(") || s.contains("<<") || s.contains("::") || s.contains(" = "));
        return brace || semi;
    }

    /**
     * 是不是图题 / 表题（“图2.1 系统功能结构图”“表4.1 测试用例表”）。
     *
     * <p>题注本来就居中、不缩进，拿正文的“缩进 2 字符”“两端对齐”去卡它，
     * 每张图都会变成三条假错。长度卡 40 字，避免把“图 3 展示了…”这种正文引用误判。
     */
    protected static boolean isCaption(ParagraphModel p) {
        if (p.isBlank()) {
            return false;
        }
        String t = compact(p.getText());
        return t.length() <= 40 && t.matches("^[图表]\\d+(\\.\\d+)*.*");
    }

    /**
     * 题注（图题/表题）的格式问题：字号、字体、对齐、行距。
     *
     * <p>解析层读不到的项（null）不判——题注常用样式定义格式，硬判会把合规文档误伤。
     * 字体允许宋体或 Times New Roman：题注里“表2.1”这类数字常单独用 TNR，
     * 而 ParagraphModel 只取首个 run 的字体。
     */
    protected static List<String> captionProblems(ParagraphModel p, double expectSize, String expectFont,
                                                  String expectAlign, Double expectSpacing) {
        List<String> problems = new ArrayList<>(4);
        if (p.getFontSize() != null && Math.abs(p.getFontSize() - expectSize) > 0.01) {
            problems.add("字号 " + fmt(p.getFontSize()) + "pt");
        }
        String font = p.getFontName();
        if (font != null && !font.contains(expectFont) && !font.contains("Times")) {
            problems.add("字体 " + font);
        }
        if (expectAlign != null && p.getAlign() != null && !expectAlign.equals(p.getAlign())) {
            problems.add("对齐 " + alignLabel(p.getAlign()));
        }
        if (expectSpacing != null && p.getLineSpacing() != null
                && Math.abs(p.getLineSpacing() - expectSpacing) > 0.05) {
            problems.add("行距 " + fmt(p.getLineSpacing()) + " 倍");
        }
        return problems;
    }

    /** 把对齐枚举翻成学生看得懂的话 */
    protected static String alignLabel(String align) {
        return switch (align) {
            case "both" -> "两端对齐";
            case "center" -> "居中";
            case "right" -> "右对齐";
            default -> "左对齐";
        };
    }

    /** 去空白后的文本，用于“目 录”“参 考 文 献”这类手打空格对不齐的标题 */
    protected static String compact(String s) {
        return s == null ? "" : s.replaceAll("[\\s\\u3000]", "");
    }

    /**
     * 数字显示：整数不带小数点，小数最多两位且去掉末尾 0。
     *
     * <p>不能统一保留一位——0.75 会变成 0.8、1.25 会变成 1.3，
     * 学生按提示去改反而改错。
     */
    protected static String fmt(double v) {
        if (Math.abs(v - Math.rint(v)) < 0.001) {
            return String.valueOf((long) Math.rint(v));
        }
        String s = String.format(java.util.Locale.ROOT, "%.2f", v);
        s = s.replaceAll("0+$", "");
        return s.endsWith(".") ? s.substring(0, s.length() - 1) : s;
    }
}
