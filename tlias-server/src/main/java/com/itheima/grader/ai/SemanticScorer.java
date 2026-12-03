package com.itheima.grader.ai;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.itheima.grader.ai.dto.AiScore;
import com.itheima.grader.parser.DocumentModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 语义评分：调 MaaS 评内容/创新/逻辑，并做<b>引用校验</b>。
 *
 * <p>引用校验的逻辑：AI 说"创新不足，因为原文说 X"，我们拿 X 去全文里找；
 * 找不到就把这一项判为无效（分数不打折，直接作废该条扣分依据）。
 * 这是所有"AI 评分"类作品里最容易被评委追问的点，必须实现。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SemanticScorer {

    private final MaaSClient client;
    private final PromptBuilder promptBuilder;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AiScore score(DocumentModel doc) {
        try {
            String content = client.chat(promptBuilder.systemPrompt(),
                    promptBuilder.buildUserPrompt(doc));
            if (content == null || content.isBlank()) {
                return AiScore.unavailable("大模型无响应");
            }

            // 去掉可能的 ```json 包裹
            content = content.trim()
                    .replaceAll("^```json\\s*", "")
                    .replaceAll("```$", "")
                    .trim();

            JsonNode root = objectMapper.readTree(content);
            AiScore s = new AiScore();
            s.setContent(root.path("content").asDouble(0));
            s.setInnovation(root.path("innovation").asDouble(0));
            s.setLogic(root.path("logic").asDouble(0));
            s.setComment(root.path("comment").asString(""));

            // TODO 贺拓境：引用校验
            //   遍历 root.path("evidences")，每条取 quote，去 doc.getFullText() 里 indexOf；
            //   找不到的，把该 dimension 的分数回调（或整体标 available=false 并记录）。
            for (JsonNode evidences : root.path("evidences")) {
                String quote = evidences.path("quote").asString("");
                String dimension = evidences.path("dimension").asString("");
                if (!doc.getFullText().contains(quote)) {
                    log.warn("应用解析失败：quote:{}, dimension:{}", quote, dimension);

                }


            }


            return s;
        } catch (Exception e) {
            log.error("语义评分失败", e);
            return AiScore.unavailable(e.getMessage());
        }
    }
}
