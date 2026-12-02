package com.itheima.grader.ai.dto;

import lombok.Data;

import java.util.List;

/**
 * MaaS 请求体（OpenAI 兼容格式）。
 */
@Data
public class ChatRequest {

    private String model;
    private List<Message> messages;
    private Double temperature = 0.2;
    private Integer max_tokens = 1500;

    @Data
    public static class Message {
        private String role;      // system / user / assistant
        private String content;

        public Message() {
        }

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}
