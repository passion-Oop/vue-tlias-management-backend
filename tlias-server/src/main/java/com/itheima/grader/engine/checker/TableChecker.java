package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import com.itheima.grader.parser.ParagraphModel;
import com.itheima.grader.parser.TableModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 表格检查器，一个类服务三条规则，靠 params 分派：
 *
 * <ul>
 *   <li>{@code threeLine}：上/下框线 0.75 磅、表头下 0.5 磅、无内部横线</li>
 *   <li>{@code size}：表内字号五号</li>
 *   <li>{@code captionAbove}：表格上方要有“表x.x 表名”题注，并查小四宋体居中</li>
 *   <li>{@code emptyCell}：数据单元格不能留白</li>
 * </ul>
 *
 * <p>只查正文区表格：封面信息表、末尾成绩评定表不按三线表 / 五号 / 题注要求。
 */
@Component
public class TableChecker extends AbstractChecker {

    @Override
    public String type() {
        return "table";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        List<TableModel> tables = bodyTables(ctx);
        if (tables.isEmpty()) {
            return new ArrayList<>();
        }
        if (ctx.getParams().containsKey("threeLine")) {
            return threeLine(ctx, tables);
        }
        if (ctx.getParams().containsKey("emptyCell")) {
            return emptyCells(ctx, tables);
        }
        // captionAbove 必须排在 size 前面：表题规则也带 size（查题注字号），
        // 先判 size 会把它当“表内字号”规则执行。
        if (ctx.getParams().containsKey("captionAbove")) {
            return caption(ctx, tables);
        }
        if (ctx.getParams().containsKey("size")) {
            return font(ctx, tables);
        }
        return new ArrayList<>();
    }

    /**
     * 只查正文区表格。同一份报告里还有封面信息表和末尾的成绩评定表，
     * 前者本来就该有框线、后者只留给教师填，拿三线表、空单元格去卡全是误报。
     */
    private static List<TableModel> bodyTables(RuleContext ctx) {
        int start = bodyStart(ctx.getDoc());
        int end = referenceStart(ctx.getDoc());
        return ctx.getDoc().getTables().stream()
                .filter(t -> t.getParagraphPosition() >= start && t.getParagraphPosition() < end)
                .toList();
    }

    /** 表内字号：读不到直接字号就不判 */
    private List<RuleResult> font(RuleContext ctx, List<TableModel> tables) {
        double expect = ctx.num("size", 10.5);

        List<RuleResult> out = new ArrayList<>();
        for (TableModel t : tables) {
            Double actual = t.getCellFontSize();
            if (actual == null || Math.abs(actual - expect) <= 0.01) {
                continue;
            }
            out.add(RuleResult.fail(ctx.getDefinition(), t.location(),
                    fmt(actual) + "pt", fmt(expect) + "pt"));
        }
        return out;
    }

    /** 表题：表格上方（跳过空行）应有“表x.x 表名”，并检查字体字号与居中 */
    private List<RuleResult> caption(RuleContext ctx, List<TableModel> tables) {
        String prefix = ctx.str("prefix", "表");
        Pattern captionPattern = Pattern.compile("^" + Pattern.quote(prefix) + "\\d+(\\.\\d+)*.*");
        List<ParagraphModel> ps = ctx.getDoc().getParagraphs();

        double expectSize = ctx.num("size", 12);
        String expectFont = ctx.str("font", "宋体");
        String expectAlign = ctx.str("align", "center");
        Double expectSpacing = ctx.getParams().containsKey("lineSpacing")
                ? ctx.num("lineSpacing", 1.25) : null;

        List<RuleResult> out = new ArrayList<>();
        for (TableModel t : tables) {
            ParagraphModel above = paragraphAbove(ps, t.getParagraphPosition());
            String text = above == null || above.getText() == null ? "" : compact(above.getText());
            if (!captionPattern.matcher(text).matches()) {
                out.add(RuleResult.fail(ctx.getDefinition(), t.location(),
                        "上方无表题", "表上方居中加“表x.x 表名”"));
                continue;
            }
            List<String> problems = captionProblems(above, expectSize, expectFont, expectAlign, expectSpacing);
            if (!problems.isEmpty()) {
                out.add(RuleResult.fail(ctx.getDefinition(), t.location(),
                        String.join("、", problems), "小四(12磅)宋体、居中、1.25倍行距"));
            }
        }
        return out;
    }

    /** 表格上方最近的非空段落（容忍中间隔着空行） */
    private static ParagraphModel paragraphAbove(List<ParagraphModel> ps, int pos) {
        for (int i = pos - 1; i >= 0 && i >= pos - 3; i--) {
            if (!ps.get(i).isBlank()) {
                return ps.get(i);
            }
        }
        return null;
    }

    /** 三线表：上下各一条 0.75 磅粗线，表头下 0.5 磅中线，行与行之间不画线 */
    private List<RuleResult> threeLine(RuleContext ctx, List<TableModel> tables) {
        double expectTop = ctx.num("topBorder", 0.75);
        double expectBottom = ctx.num("bottomBorder", 0.75);
        double expectMiddle = ctx.num("middleBorder", 0.5);
        boolean allowInner = ctx.bool("innerBorder", false);

        List<RuleResult> out = new ArrayList<>();
        for (TableModel t : tables) {
            List<String> problems = new ArrayList<>(3);
            // 边框没写（套用 Table Grid 样式）时不下结论，只报能确认的
            Double top = t.getTopBorderWidth();
            Double bottom = t.getBottomBorderWidth();
            Double middle = t.getMiddleBorderWidth();
            if (top != null && Math.abs(top - expectTop) > 0.01) {
                problems.add("上框线 " + fmt(top) + " 磅");
            }
            if (bottom != null && Math.abs(bottom - expectBottom) > 0.01) {
                problems.add("下框线 " + fmt(bottom) + " 磅");
            }
            if (middle != null && Math.abs(middle - expectMiddle) > 0.01) {
                problems.add("表头下框线 " + fmt(middle) + " 磅");
            }
            if (!allowInner && t.isHasInnerHorizontalBorder()) {
                problems.add("存在内部横线");
            }
            if (problems.isEmpty()) {
                continue;
            }
            out.add(RuleResult.fail(ctx.getDefinition(), t.location(),
                    String.join("、", problems),
                    "上/下框线 " + fmt(expectTop) + " 磅、表头下框线 " + fmt(expectMiddle) + " 磅、无内部横线"));
        }
        return out;
    }

    /** 空单元格：表头可以空，数据行留白说明没填 */
    private List<RuleResult> emptyCells(RuleContext ctx, List<TableModel> tables) {
        int maxReports = ctx.integer("maxReports", 5);
        List<RuleResult> out = new ArrayList<>();
        int total = 0;

        for (TableModel t : tables) {
            List<List<String>> cells = t.getCells();
            if (cells == null) {
                continue;
            }
            for (int r = 0; r < cells.size(); r++) {
                List<String> row = cells.get(r);
                for (int c = 0; c < row.size(); c++) {
                    String cell = row.get(c);
                    if (cell != null && !cell.isBlank()) {
                        continue;
                    }
                    total++;
                    addCapped(out, ctx,
                            t.location() + " 第 " + (r + 1) + " 行第 " + (c + 1) + " 列",
                            "空", "—", maxReports);
                }
            }
        }
        addSummary(out, ctx, total, maxReports, "填上内容或 —");
        return out;
    }
}
