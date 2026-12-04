package com.itheima.grader.ai.dto;

import lombok.Data;

import java.util.List;

/**
 * MaaS 响应体。
 */
@Data
public class ChatResponse {

    private List<Choice> choices;

    @Data
    public static class Choice {
        private Message message;
        private String finish_reason;
    }

    @Data
    public static class Message {
        private String role;
        private String content;
    }

    /** 取第一条回答的文本，取不到返回空串 */
    public String content() {
        if (choices == null || choices.isEmpty() || choices.getFirst().getMessage() == null) {
            return "";
        }
        return choices.getFirst().getMessage().getContent();
    }
}
