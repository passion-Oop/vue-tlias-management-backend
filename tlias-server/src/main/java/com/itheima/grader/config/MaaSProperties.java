package com.itheima.grader.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 华为云 MaaS 配置，对应 application.yml 的 maas.* 段。
 *
 * <p>baseUrl 形如 https://api.modelarts-maas.com/openai/v1（OpenAI 兼容）。
 * 密钥不要写进 yml，用环境变量 MAAS_API_KEY 注入。
 */
@Data
@Component
@ConfigurationProperties(prefix = "maas")
public class MaaSProperties {

    /** 是否启用 AI 评分，false 时只跑硬规则（省 token，也用于演示降级） */
    private boolean enabled = true;

    private String baseUrl;
    private String apiKey;
    private String model = "deepseek-v4.1-flash-1017";

    /** 连接超时（毫秒） */
    private int connectTimeout = 5000;

    /** 读超时（毫秒）。大模型慢，给 30 秒 */
    private int readTimeout = 30000;

    /** 失败重试次数 */
    private int retry = 1;
}
