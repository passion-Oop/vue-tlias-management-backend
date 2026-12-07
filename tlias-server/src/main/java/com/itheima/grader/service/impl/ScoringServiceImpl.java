package com.itheima.grader.service.impl;

import com.itheima.common.exception.BizException;
import com.itheima.common.result.ResultCode;
import com.itheima.grader.ai.SemanticScorer;
import com.itheima.grader.engine.RuleEngine;
import com.itheima.grader.mapper.ReportMapper;
import com.itheima.grader.mapper.RuleHitMapper;
import com.itheima.grader.parser.DocumentModel;
import com.itheima.grader.parser.DocxParser;
import com.itheima.grader.service.ScoringService;
import com.itheima.grader.vo.ScoreDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

/**
 * 评分编排实现（骨架）。
 *
 * <p>主干五步：解析 docx → 跑规则 → 调 AI → 汇总 → 落库。
 *
 * <p>评分口径：
 * <ul>
 *   <li>格式分：100 起扣，ERROR 5 分 / WARN 2 分 / INFO 0.5 分，最低 0；</li>
 *   <li>同一条 ruleId 只扣一次（逐段命中的规则不能把分数打穿），但命中位置全部保留；</li>
 *   <li>AI 三项：内容 0.55 / 创新 0.20 / 逻辑 0.25；</li>
 *   <li>总分 = 格式分 × 0.7 + AI 加权分 × 0.3；</li>
 *   <li>AI 不可用时：三项置 0、备注写降级原因，总分 = 格式分。</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScoringServiceImpl implements ScoringService {

    /** 硬规则占 70%，AI 语义占 30% */
    private static final double RULE_WEIGHT = 0.7;
    private static final double AI_WEIGHT = 0.3;
    /** AI 三项内部权重，加起来等于 1 */
    private static final double AI_CONTENT = 0.55;
    private static final double AI_INNOVATION = 0.20;
    private static final double AI_LOGIC = 0.25;

    private final DocxParser docxParser;
    private final RuleEngine ruleEngine;
    private final SemanticScorer semanticScorer;
    private final ReportMapper reportMapper;
    private final RuleHitMapper ruleHitMapper;

    @Override
    @Transactional
    public ScoreDetailVO score(Long reportId, String filePath) {

        try {
            InputStream inputStream = new URL(filePath).openStream();
            DocumentModel documentModel = docxParser.parse(inputStream);

        } catch (Exception e) {
            throw new BizException(ResultCode.SCORING_FAILED, e.getMessage());
        }
        // TODO ① FileInputStream → docxParser.parse(in) 得到 DocumentModel
        // TODO ② ruleEngine.run(doc) 得到 List<RuleResult>
        // TODO ③ semanticScorer.score(doc) 得到 AiScore（可能不可用）
        // TODO ④ 汇总（建议拆私有方法 merge）：格式分、AI 三项、总分
        // TODO ⑤ 落库（建议拆私有方法 persist）：
        //          rule_hit 先 deleteByReportId 再 batchInsert；
        //          report 更新总分/三项分/aiComment/scoreTime
        // TODO ⑥ 任一步异常 → BizException(ResultCode.SCORING_FAILED, e.getMessage())
        // 提示：AI 不可用时不要假装给分，三项写 0，aiComment 说明原因。
        throw new UnsupportedOperationException("TODO: 实现 score");
    }
}
