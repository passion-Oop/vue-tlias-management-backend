package com.itheima.grader.ai.dto;

import lombok.Data;

/**
 * AI 三项主观分。
 *
 * <p>三项之外的一切都是硬规则判的——这是"既准又省钱"的分界线。
 */
@Data
public class AiScore {

    /** 内容分 0–100 */
    private Double content = 0.0;

    /** 创新分 0–100 */
    private Double innovation = 0.0;

    /** 逻辑分 0–100 */
    private Double logic = 0.0;

    /** 总评一句话 */
    private String comment;

    /** AI 是否可用；false 时上层要降级，不能当 0 分算 */
    private boolean available = true;

    /** 不可用原因 */
    private String failReason;

    public static AiScore unavailable(String reason) {
        AiScore s = new AiScore();
        s.setAvailable(false);
        s.setFailReason(reason);
        return s;
    }
}
