package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import com.itheima.grader.parser.ParagraphModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 两端对齐检查器。
 *
 * <p>只管正文段落：标题居中是 H1_FORMAT 那条规则的活，在这里再判一次
 * 会让学生看到“一级标题应为两端对齐”这种互相打架的建议。
 */
@Component
public class AlignChecker extends AbstractChecker {

    @Override
    public String type() {
        return "align";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        List<RuleResult> out = new ArrayList<>();
        String expected = ctx.str("align", "both");
        // 逐段逐条报会把格式分打穿：真实报告 172 段正文里有 124 段不合规，
        // INFO 每条扣 0.5 就是 62 分。所以只明细前 N 段，其余合并成一条。
        int maxReports = ctx.integer("maxReports", 3);
        int total = 0;
        int start = bodyStart(ctx.getDoc());
        int end = referenceStart(ctx.getDoc());

        for (ParagraphModel p : ctx.getDoc().getParagraphs()) {
            if (p.getIndex() < start || p.getIndex() >= end) {
                continue;   // 封面/目录/参考文献不按正文对齐查
            }
            // 跳过标题（有自己的规则）与空行（没有对齐意义）
            if (p.getOutlineLevel() != null || p.isBlank()) {
                continue;
            }
            if (isCodeParagraph(p)) {
                continue;   // 代码左对齐是正常的
            }
            if (isCaption(p)) {
                continue;   // 图题/表题本来就居中
            }

            // 段落没写 jc 时 align 为 null：按 Word 默认的左对齐算。
            // 如果模板在 Normal 样式里统一设了两端对齐，这里要改成 continue——
            // 宁可少报一条，也不能把满篇正文误判成“对齐错误”。
            String actual = p.getAlign() == null ? "left" : p.getAlign();
            if (actual.equals(expected)) {
                continue;
            }

            total++;
            if (out.size() < maxReports) {
                out.add(RuleResult.fail(ctx.getDefinition(), p.location(),
                        label(actual), label(expected)));
            }
        }

        if (total > maxReports) {
            RuleResult summary = RuleResult.fail(ctx.getDefinition(),
                    "全文共 " + total + " 段正文", "不合规", label(expected));
            summary.setMessage("全文有 " + total + " 段正文不是" + label(expected)
                    + "，此处只列出前 " + maxReports + " 段");
            out.add(summary);
        }
        return out;
    }

    /** 把枚举值翻成学生看得懂的话，message 里 {actual}/{expected} 会直接替换 */
    private static String label(String align) {
        return switch (align) {
            case "both" -> "两端对齐";
            case "center" -> "居中";
            case "right" -> "右对齐";
            default -> "左对齐";
        };
    }
}
