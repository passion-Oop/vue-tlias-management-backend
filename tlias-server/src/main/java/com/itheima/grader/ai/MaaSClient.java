package com.itheima.grader.ai;

import tools.jackson.databind.ObjectMapper;
import com.itheima.grader.ai.dto.ChatRequest;
import com.itheima.grader.ai.dto.ChatResponse;
import com.itheima.grader.config.MaaSProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

/**
 * 华为云 MaaS 客户端（OpenAI 兼容接口）。
 *
 * <p>JDK 自带 HttpClient 就够，不用引第三方 SDK —— 这省掉了一堆依赖冲突。
 *
 * <p>三次容错：连接超时 5s、读超时 30s、失败重试 1 次。
 * 全部失败返回 null，由 SemanticScorer 降级。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MaaSClient {

    private final MaaSProperties props;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 调一次大模型，返回原始内容；失败返回 null */
    public String chat(String systemPrompt, String userPrompt) {
        if (!props.isEnabled()) {
            log.info("MaaS 未启用，跳过 AI 评分");
            return null;
        }

        ChatRequest req = new ChatRequest();
        req.setModel(props.getModel());
        req.setMessages(List.of(
                new ChatRequest.Message("system", systemPrompt),
                new ChatRequest.Message("user", userPrompt)
        ));

        for (int attempt = 0; attempt <= props.getRetry(); attempt++) {
            try {
                String body = objectMapper.writeValueAsString(req);
                HttpClient client = HttpClient.newBuilder()
                        .connectTimeout(Duration.ofMillis(props.getConnectTimeout()))
                        .build();
                HttpRequest httpReq = HttpRequest.newBuilder()
                        .uri(URI.create(props.getBaseUrl() + "/chat/completions"))
                        .timeout(Duration.ofMillis(props.getReadTimeout()))
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + props.getApiKey())
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build();

                HttpResponse<String> resp = client.send(httpReq,
                        HttpResponse.BodyHandlers.ofString());

                if (resp.statusCode() == 200) {
                    ChatResponse cr = objectMapper.readValue(resp.body(), ChatResponse.class);
                    return cr.content();
                }
                log.warn("MaaS 返回 {}，第 {} 次尝试", resp.statusCode(), attempt + 1);

            } catch (Exception e) {
                log.warn("MaaS 调用异常（第 {} 次）：{}", attempt + 1, e.getMessage());
            }
        }
        return null;
    }
}
