package com.itheima.grader.ai.dto;

import lombok.Data;

/**
 * AI 三项主观分。
 *
 * <p>三项之外的一切都是硬规则判的——这是"既准又省钱"的分界线。
 */
@Data
public class AiScore {

    /** 维度名：与 PromptBuilder 输出的 JSON key、evidences.dimension 必须一字不差 */
    public static final String DIM_CONTENT = "content";
    public static final String DIM_INNOVATION = "innovation";
    public static final String DIM_LOGIC = "logic";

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

    private Double credibility;

    private Integer invalidCount;

    /**
     * 按维度降级：该维度的证据全部不成立时置 false。
     *
     * <p>置 false 的维度不参与加权（权重由剩余维度重新归一化），也不写入分数。
     */
    private boolean contentAvailable = true;
    private boolean innovationAvailable = true;
    private boolean logicAvailable = true;

    /** 把某个维度标为不可用；不认识的维度名直接忽略 */
    public void markUnavailable(String dimension) {
        switch (dimension) {
            case DIM_CONTENT -> contentAvailable = false;
            case DIM_INNOVATION -> innovationAvailable = false;
            case DIM_LOGIC -> logicAvailable = false;
            default -> {
                // 模型给了别的维度名，不影响三维护的可用性
            }
        }
    }

    /** 三个维度都不可用 → 整块 AI 分作废，上游按“仅格式评分”降级 */
    public boolean allDimensionsUnavailable() {
        return !contentAvailable && !innovationAvailable && !logicAvailable;
    }

    public static AiScore unavailable(String reason) {
        AiScore s = new AiScore();
        s.setAvailable(false);
        s.setFailReason(reason);
        return s;
    }
}
