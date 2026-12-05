package com.itheima.grader.service.impl;

import com.itheima.grader.ai.SemanticScorer;
import com.itheima.grader.ai.dto.AiScore;
import com.itheima.grader.engine.RuleEngine;
import com.itheima.grader.engine.RuleResult;
import com.itheima.grader.entity.Report;
import com.itheima.grader.entity.RuleHit;
import com.itheima.grader.mapper.ReportMapper;
import com.itheima.grader.mapper.RuleHitMapper;
import com.itheima.grader.parser.DocxParser;
import com.itheima.grader.parser.DocumentModel;
import com.itheima.grader.service.ScoringService;
import com.itheima.grader.vo.ScoreDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 评分编排实现。
 *
 * <p><b>这 10 行就是整个项目的主干</b>——答辩时指着这段讲：
 * 解析 → 规则 → AI → 汇总 → 落库，五步，每步一个能力包。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScoringServiceImpl implements ScoringService {

    /** 硬规则占 70%，AI 语义占 30%。改权重只动这两个常量 */
    private static final double RULE_WEIGHT = 0.7;
    private static final double AI_WEIGHT = 0.3;
    /** AI 三项（内容/创新/逻辑）内部再分配，加起来等于 1 */
    private static final double AI_CONTENT = 0.55;
    private static final double AI_INNOVATION = 0.20;
    private static final double AI_LOGIC = 0.25;

    private final DocxParser docxParser;
    private final RuleEngine ruleEngine;
    private final SemanticScorer semanticScorer;
    private final ReportMapper reportMapper;
    private final RuleHitMapper ruleHitMapper;

    @Override
    public ScoreDetailVO score(Long reportId, String filePath) {
        long t0 = System.currentTimeMillis();
        try (InputStream in = new FileInputStream(filePath)) {
            // ① 解析：docx → 内存对象
            DocumentModel doc = docxParser.parse(in);
            long t1 = System.currentTimeMillis();

            // ② 规则判定：纯 Java，零成本
            List<RuleResult> hits = ruleEngine.run(doc);
            long t2 = System.currentTimeMillis();

            // ③ 语义评分：调 MaaS，慢，失败要能降级
            AiScore ai = semanticScorer.score(doc);
            long t3 = System.currentTimeMillis();

            // ④ 汇总：硬规则 70% + AI 30%
            ScoreDetailVO vo = merge(reportId, hits, ai);

            // ⑤ 落库：report 更新分数、rule_hit 批量插入
            persist(vo, hits);

            log.info("评分完成 reportId={} 总分={} 解析{}ms 规则{}ms AI{}ms 命中{}条",
                    reportId, vo.getTotalScore(), t1 - t0, t2 - t1, t3 - t2,
                    hits.stream().filter(h -> !h.isPassed()).count());
            return vo;

        } catch (Exception e) {
            log.error("评分失败 reportId={}", reportId, e);
            throw new com.itheima.common.exception.BizException(
                    com.itheima.common.result.ResultCode.SCORING_FAILED, e.getMessage());
        }
    }

    /** 汇总：格式分（规则）+ 内容分（AI）→ 总分 */
    private ScoreDetailVO merge(Long reportId, List<RuleResult> hits, AiScore ai) {
        ScoreDetailVO vo = new ScoreDetailVO();
        vo.setReportId(reportId);

        // 格式分：100 分起扣，ERROR 5 分、WARN 2 分、INFO 0.5 分，最低 0
        // 同一条规则只扣一次：字号、对齐这类规则是逐段命中的（真实报告 172 段正文能命中 124 条），
        // 按“条”扣分会让一条规则把格式分打穿；命中的位置仍然全部展示给学生。
        double format = 100.0;
        List<ScoreDetailVO.HitVO> hitVOs = new ArrayList<>();
        Set<String> deductedRules = new HashSet<>();
        for (RuleResult r : hits) {
            if (r.isPassed()) {
                continue;
            }
            if (deductedRules.add(r.getRuleId())) {
                format -= r.getLevel().getDeduct();
            }
            ScoreDetailVO.HitVO hv = new ScoreDetailVO.HitVO();
            hv.setRuleId(r.getRuleId());
            hv.setRuleName(r.getRuleName());
            hv.setLevel(r.getLevel().name());
            hv.setLocation(r.getLocation());
            hv.setActual(r.getActual());
            hv.setExpected(r.getExpected());
            hv.setMessage(r.getMessage());
            hv.setSuggestion(r.getSuggestion());
            hitVOs.add(hv);
        }
        format = Math.max(0, format);
        vo.setFormatScore(round(format));
        vo.setHits(hitVOs);

        if (ai != null && ai.isAvailable()) {
            vo.setAiAvailable(true);
        } else {
            // AI 不可用：不扣分、不假装给了分，把 30% 权重让给硬规则，并在页面提示
            vo.setAiAvailable(false);
            vo.setContentScore(0.0);
            vo.setInnovationScore(0.0);
            vo.setLogicScore(0.0);
            vo.setAiComment("AI 评委暂不可用（" + (ai == null ? "未配置密钥" : ai.getFailReason())
                    + "），本次仅按格式规则评分");
        }

        double aiTotal = 0.0;
        if (Boolean.TRUE.equals(vo.getAiAvailable())) {
            aiTotal = aiWeightedTotal(vo, ai);
        }
        double total;
        if (Boolean.TRUE.equals(vo.getAiAvailable())) {
            total = vo.getFormatScore() * RULE_WEIGHT + aiTotal * AI_WEIGHT;
        } else {
            // 降级：只有格式分时，按百分制直接给格式分，避免"AI 挂了分数腰斩"
            total = vo.getFormatScore();
        }
        vo.setTotalScore(round(total));
        return vo;
    }

    /**
     * AI 三项加权，支持按维度降级。
     *
     * <p>某一维的证据全部不成立时，这一维不进加权，<b>剩余维度权重重新归一化</b>——
     * 避免“模型编了一条引用，30% 权重全废”。三维全废时 SemanticScorer 已提前返回不可用，
     * 不会走到这里。
     */
    private double aiWeightedTotal(ScoreDetailVO vo, AiScore ai) {
        double cw = ai.isContentAvailable() ? AI_CONTENT : 0.0;
        double iw = ai.isInnovationAvailable() ? AI_INNOVATION : 0.0;
        double lw = ai.isLogicAvailable() ? AI_LOGIC : 0.0;

        // 降级维度不给分：写 0 而不写模型原始分，避免页面上出现“依据不成立但 92 分”的假象
        vo.setContentScore(cw == 0 ? 0.0 : round(ai.getContent()));
        vo.setInnovationScore(iw == 0 ? 0.0 : round(ai.getInnovation()));
        vo.setLogicScore(lw == 0 ? 0.0 : round(ai.getLogic()));

        List<String> degraded = new ArrayList<>(3);
        if (cw == 0) {
            degraded.add("内容");
        }
        if (iw == 0) {
            degraded.add("创新");
        }
        if (lw == 0) {
            degraded.add("逻辑");
        }
        String comment = ai.getComment() == null ? "" : ai.getComment();
        if (!degraded.isEmpty()) {
            comment = (comment.isBlank() ? "" : comment + " ")
                    + "其中" + String.join("、", degraded) + "维度的引用依据不成立，未计入总分。";
        }
        vo.setAiComment(comment);

        double wSum = cw + iw + lw;
        if (wSum == 0) {
            return 0.0;
        }
        return (nz(vo.getContentScore()) * cw
                + nz(vo.getInnovationScore()) * iw
                + nz(vo.getLogicScore()) * lw) / wSum;
    }

    /** 落库：report 更新分数、rule_hit 先删后批量插入（重评幂等） */
    private void persist(ScoreDetailVO vo, List<RuleResult> hits) {
        Long reportId = vo.getReportId();
        ruleHitMapper.deleteByReportId(reportId);

        List<RuleHit> rows = new ArrayList<>();
        for (ScoreDetailVO.HitVO h : vo.getHits()) {
            RuleHit r = new RuleHit();
            r.setReportId(reportId);
            r.setRuleId(h.getRuleId());
            r.setRuleName(h.getRuleName());
            r.setLevel(h.getLevel());
            r.setLocation(h.getLocation());
            r.setActual(h.getActual());
            r.setExpected(h.getExpected());
            r.setMessage(h.getMessage());
            r.setSuggestion(h.getSuggestion());
            rows.add(r);
        }
        if (!rows.isEmpty()) {
            ruleHitMapper.batchInsert(rows);
        }

        Report report = new Report();
        report.setId(reportId);
        report.setTotalScore(vo.getTotalScore());
        report.setFormatScore(vo.getFormatScore());
        report.setContentScore(vo.getContentScore());
        report.setInnovationScore(vo.getInnovationScore());
        report.setLogicScore(vo.getLogicScore());
        report.setAiComment(vo.getAiComment());
        report.setScoreTime(LocalDateTime.now());
        reportMapper.updateScore(report);
    }

    private static double nz(Double d) {
        return d == null ? 0.0 : d;
    }

    private static double round(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
