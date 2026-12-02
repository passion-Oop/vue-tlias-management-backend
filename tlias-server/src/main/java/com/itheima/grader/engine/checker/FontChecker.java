package com.itheima.grader.engine.checker;

import com.itheima.grader.engine.RuleContext;
import com.itheima.grader.engine.RuleResult;
import com.itheima.grader.parser.ParagraphModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 正文字体检查器：字号 + 字体。
 *
 * <p>跳过空行、标题、代码段——只查"正文"。
 */
@Component
public class FontChecker extends AbstractChecker {

    @Override
    public String type() {
        return "font";
    }

    @Override
    public List<RuleResult> check(RuleContext ctx) {
        double expectSize = ctx.num("size", 12);        // 小四
        String expectFont = ctx.str("font", "宋体");
        List<RuleResult> out = new ArrayList<>();

        // 正文区从第一个一级标题开始：封面、任务书、目录都不该按正文查
        int bodyStart = Integer.MAX_VALUE;
        for (ParagraphModel p0 : ctx.getDoc().getParagraphs()) {
            if (Integer.valueOf(0).equals(p0.getOutlineLevel())) {
                bodyStart = p0.getIndex();
                break;
            }
        }

        for (ParagraphModel p : ctx.getDoc().getParagraphs()) {
            if (p.isBlank() || p.getOutlineLevel() != null) {
                continue;   // 空行和标题不查
            }
            if (p.getIndex() < bodyStart) {
                continue;   // 封面/任务书/目录区域
            }
            if (p.getFontSize() != null && p.getFontSize() <= 10.5
                    && (p.getFontName() == null || p.getFontName().contains("Consolas")
                        || p.getFontName().contains("Courier"))) {
                continue;   // 代码段：五号等宽，本来就不该按正文查
            }
            if (p.getFontSize() != null && Math.abs(p.getFontSize() - expectSize) > 0.01) {
                // 一次文档几十个段落，同一个错只报前 5 个，否则问题列表刷屏
                if (out.size() >= 5) {
                    continue;
                }
                out.add(RuleResult.fail(ctx.getDefinition(), p.location(),
                        p.getFontSize() + "pt", expectSize + "pt"));
                continue;
            }
            if (p.getFontName() != null && !p.getFontName().contains(expectFont)
                    && !p.getFontName().contains("Times")) {
                if (out.size() >= 5) {
                    continue;
                }
                out.add(RuleResult.fail(ctx.getDefinition(), p.location(),
                        p.getFontName(), expectFont));
            }
        }
        return out;
    }
}
