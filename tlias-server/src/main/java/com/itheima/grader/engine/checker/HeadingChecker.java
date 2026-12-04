package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import com.itheima.grader.parser.DocumentModel;
import com.itheima.grader.parser.ParagraphModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 标题检查器：字号、字体、加粗、居中、大纲级别。
 *
 * <p>对应模板"正文说明页"第 60–62 段：一级标题小二黑体加粗居中，二级四号黑体。
 */
@Component
public class HeadingChecker extends AbstractChecker {

    @Override
    public String type() {
        return "heading";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        int level = ctx.integer("level", 1) - 1;          // yaml 里写 1/2/3，这里转 0/1/2
        double expectSize = ctx.num("size", 18);
        String expectFont = ctx.str("font", "黑体");
        boolean expectBold = ctx.bool("bold", true);
        String expectAlign = ctx.str("align", "center");

        DocumentModel doc = ctx.getDoc();
        List<ParagraphModel> list = doc.headings(level);
        List<RuleResult> out = new ArrayList<>();

        // 一个标题都没有：可能是大纲级别没设（很多学生用手动加粗"冒充"标题）
        // 没有这一级标题不算错（很多报告就没有三级标题），只提示
        if (list.isEmpty()) {
            if (level == 0) {
                out.add(RuleResult.fail(ctx.getDefinition(), "全文",
                        "未找到任何一级标题",
                        "应为 Word 内置标题样式（大纲级别 1）"));
            }
            return out;
        }

        // 这条规则只查"段前分页"，不重复查字体和对齐
        boolean pageBreakOnly = ctx.bool("pageBreakBefore", false);
        if (pageBreakOnly) {
            for (ParagraphModel p0 : list) {
                if (!Boolean.TRUE.equals(p0.getPageBreakBefore())) {
                    out.add(RuleResult.fail(ctx.getDefinition(), p0.location(),
                            "未勾选段前分页", "段前分页"));
                }
            }
            return out;
        }

        for (ParagraphModel p : list) {
            // 字号
            if (p.getFontSize() != null && Math.abs(p.getFontSize() - expectSize) > 0.01) {
                out.add(RuleResult.fail(ctx.getDefinition(), p.location(),
                        p.getFontSize() + "pt", expectSize + "pt"));
            }
            // 字体
            if (p.getFontName() != null && !p.getFontName().contains(expectFont)) {
                out.add(RuleResult.fail(ctx.getDefinition(), p.location(),
                        p.getFontName(), expectFont));
            }
            // 加粗（双向判：模板要求三级标题不加粗，只判“该粗没粗”会漏掉“不该粗却粗了”）
            if (p.getBold() != null && p.getBold() != expectBold) {
                out.add(RuleResult.fail(ctx.getDefinition(), p.location(),
                        expectBold ? "未加粗" : "多余加粗",
                        expectBold ? "加粗" : "不加粗"));
            }
            // 对齐
            if (p.getAlign() != null && !expectAlign.equals(p.getAlign())) {
                out.add(RuleResult.fail(ctx.getDefinition(), p.location(),
                        p.getAlign(), expectAlign));
            }
        }
        return out;
    }
}
