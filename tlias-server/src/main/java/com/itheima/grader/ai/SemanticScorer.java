package com.itheima.grader.ai;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.itheima.grader.ai.dto.AiScore;
import com.itheima.grader.parser.DocumentModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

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
            s.setContent(root.path(AiScore.DIM_CONTENT).asDouble(0));
            s.setInnovation(root.path(AiScore.DIM_INNOVATION).asDouble(0));
            s.setLogic(root.path(AiScore.DIM_LOGIC).asDouble(0));
            s.setComment(root.path("comment").asString(""));

            if (root.path("evidences").isEmpty()) {
                return AiScore.unavailable("AI 未提供评分依据");
            }

            int evidencesCount = root.path("evidences").size();
            int invalid = 0;
            // 维度 → [证据总数, 失效数]，用来判断“这一维还有没有可验证的依据”
            Map<String, int[]> dimStat = new HashMap<>();

            for (JsonNode evidences : root.path("evidences")) {

                String dimension = normalizeDimension(evidences.path("dimension").asString(""));
                String quote = evidences.path("quote").asString("");
                dimStat.computeIfAbsent(dimension, k -> new int[2])[0]++;

                // 空 quote 也算失效：contains("") 恒为 true，不拦会让可信度虚高
                if (!quote.isBlank() && doc.getFullText().contains(quote)) {
                    continue;
                }

                log.warn("引用校验未命中：dimension={}, quote={}", dimension, quote);
                addBack(s, dimension, evidences.path("deduct").asDouble(0));
                dimStat.get(dimension)[1]++;
                invalid++;
            }
            s.setInvalidCount(invalid);

            // 按维度降级：某一维的证据全军覆没 -> 只废这一维，其余维度照常参与加权
            dimStat.forEach((dim, stat) -> {
                if (stat[0] > 0 && stat[1] == stat[0]) {
                    s.markUnavailable(dim);
                }
            });

            if (s.allDimensionsUnavailable()) {
                return AiScore.unavailable("三个维度的引用依据均不成立");
            }

            // 可信度只作展示：有效证据占比
            s.setCredibility(1 - (double) invalid / evidencesCount);

            return s;
        } catch (Exception e) {
            log.error("语义评分失败", e);
            return AiScore.unavailable(e.getMessage());
        }
    }

    /** 维度名归一化：模型可能返回 "Innovation"、“ 创新 ”这类写法 */
    private static String normalizeDimension(String raw) {
        String d = raw == null ? "" : raw.trim().toLowerCase();
        return switch (d) {
            case "内容" -> AiScore.DIM_CONTENT;
            case "创新" -> AiScore.DIM_INNOVATION;
            case "逻辑" -> AiScore.DIM_LOGIC;
            default -> d;
        };
    }

    /** 失效依据 → 把这一维那个扣分加回去（与 PromptBuilder 的“100 - Σdeduct”互逆） */
    private static void addBack(AiScore s, String dimension, double deduct) {
        switch (dimension) {
            case AiScore.DIM_CONTENT -> s.setContent(cap(s.getContent() + deduct));
            case AiScore.DIM_INNOVATION -> s.setInnovation(cap(s.getInnovation() + deduct));
            case AiScore.DIM_LOGIC -> s.setLogic(cap(s.getLogic() + deduct));
            default -> {
                // 维度名不认识：不算回调，但已计入 invalid
            }
        }
    }

    /** 防御模型不遵守“100 - Σdeduct”：回补后不超过 100 */
    private static double cap(double v) {
        return Math.min(100.0, v);
    }
}
