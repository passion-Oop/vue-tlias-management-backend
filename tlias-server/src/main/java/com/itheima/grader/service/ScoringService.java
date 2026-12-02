package com.itheima.grader.service;

import com.itheima.grader.vo.ScoreDetailVO;

/**
 * 评分编排：解析 → 规则 → AI → 汇总 → 落库。
 *
 * <p>这是整个系统的骨架，只做编排，不写任何具体判定逻辑。
 */
public interface ScoringService {

    /**
     * 对一份报告评分并落库。
     *
     * @param reportId 报告 id
     * @param filePath 文件绝对路径（就是带 .docx 后缀的那个真实文件）
     * @return 评分结果（含问题清单）
     */
    ScoreDetailVO score(Long reportId, String filePath);
}
