package com.itheima.grader.ai;

import com.itheima.grader.parser.DocumentModel;
import com.itheima.grader.parser.ParagraphModel;
import org.springframework.stereotype.Component;

/**
 * 拼 prompt。
 *
 * <p><b>核心约束：每一条扣分必须引用原文</b>。引不出原文的扣分，上层直接作废——
 * 这是防大模型幻觉的唯一可靠手段，也是答辩时最能讲的一段设计。
 */
@Component
public class PromptBuilder {

    private static final String SYSTEM = """
            你是一名严谨的高校课程设计报告评审老师。
            你的任务：读完学生报告后，给出"内容、创新、逻辑"三项分数（0-100），并说明理由。

            硬性要求：
            1. 每一项扣分都必须在 evidences 里给出原文片段（从报告里逐字摘抄，不少于 15 字），并且给出扣除分数deduct。
            2. 摘抄必须能在原文中找到；找不到的扣分视为无效。
            3. 只评价这三项，不要评价格式（格式由程序判定）。
            4. 只输出 JSON，不要任何解释性文字。
            5. 每个维度从 100 分起扣，100 - 该维度分数 应等于该维度所有 deduct 之和；每条 deduct 取值 3–10 分。
            6. evidences[].dimension 只能是 content、innovation、logic 三者之一，小写英文，不要写中文或大写。
            7. 只输出一个完整、合法的 JSON 对象，不要分片，不要加 data: 之类的前缀，不要用 ``` 包裹。
            输出格式：
            {
              "content": 78,
              "innovation": 65,
              
              "logic": 82,
              "comment": "一句话总评",
              "evidences": [
                {"dimension": "innovation", "quote": "原文片段（逐字摘抄，不要带换行）", "deduct": 8, "reason": "扣分理由"}
              ]
            }
            """;

    /** 报告太长会超 token，先压缩成"章节标题 + 每段前 40 字" */
    public String buildUserPrompt(DocumentModel doc) {
        StringBuilder sb = new StringBuilder();
        sb.append("下面是学生课程设计报告的摘要（已省略格式信息，每段最多 60 字）。\n\n");
        sb.append("注意：引用原文时只能摘抄上面出现过的那部分文字，不要拼接相邻两段，不要自己补字。\n\n");

        int count = 0;
        for (ParagraphModel p : doc.getParagraphs()) {
            if (p.isBlank() || count >= 120) {
                continue;
            }
            String text = p.getText().trim();
            if (p.getOutlineLevel() != null) {
                sb.append("\n【").append(text).append("】\n");
            } else {
                sb.append(text, 0, Math.min(text.length(), 60)).append("\n");
            }
            count++;
        }
        sb.append("\n全文约 ").append(doc.wordCount()).append(" 字。请按要求输出 JSON。");
        return sb.toString();
    }

    public String systemPrompt() {
        return SYSTEM;
    }
}
