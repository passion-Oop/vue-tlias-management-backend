package com.itheima.grader.service.impl;

import com.itheima.common.exception.BizException;
import com.itheima.common.result.ResultCode;
import com.itheima.common.security.DataScope;
import com.itheima.system.clazz.entity.Clazz;
import com.itheima.grader.mapper.StatisticsMapper;
import com.itheima.grader.service.StatisticsService;
import com.itheima.grader.vo.ClassStatVO;
import com.itheima.system.clazz.mapper.ClazzMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 学情统计实现。
 *
 * <p>三条 SQL 已经在 StatisticsMapper.xml 里：summary / distribution / topProblems。
 * 这里只做拼装与口径换算（比率、补零档位、排序）。
 */
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    /** 五个分数档，顺序固定，缺的补 0，避免前端拿到跳档的图例 */
    private static final String[] BUCKETS = {"90以上", "80-89", "70-79", "60-69", "60以下"};

    private final StatisticsMapper statisticsMapper;
    private final ClazzMapper clazzMapper;

    @Override
    public ClassStatVO classStat(Long clazzId) {
        ClassStatVO vo = new ClassStatVO();
        vo.setClazzId(clazzId);

        Clazz clazz = clazzMapper.getById(clazzId.intValue());
        Integer teacherId = DataScope.teacherId();
        if (teacherId != null && (clazz == null || !teacherId.equals(clazz.getMasterId()))) {
            throw new BizException(ResultCode.PARAM_ERROR, "无权访问该班级的数据");
        }
        if (clazz != null) {
            vo.setClassName(clazz.getName());
        }
        vo.setStudentCount(statisticsMapper.countStudents(clazzId));

        Map<String, Object> summary = statisticsMapper.summary(clazzId);
        long scored = summary == null ? 0L : toLong(summary.get("scoredCount"));
        long passed = summary == null ? 0L : toLong(summary.get("passCount"));
        double avg = summary == null ? 0D : toDouble(summary.get("avgScore"));

        vo.setScoredCount((int) scored);
        vo.setAvgScore(round(avg, 1));
        vo.setPassRate(scored == 0 ? 0D : round(passed * 1.0 / scored, 3));

        Map<String, Integer> dist = new LinkedHashMap<>();
        for (String b : BUCKETS) {
            dist.put(b, 0);
        }
        List<Map<String, Object>> rows = statisticsMapper.distribution(clazzId);
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                String bucket = String.valueOf(row.get("bucket"));
                dist.put(bucket, (int) toLong(row.get("cnt")));
            }
        }
        vo.setDistribution(dist);

        List<Map<String, Object>> tops = statisticsMapper.topProblems(clazzId, 5);
        if (tops != null) {
            for (Map<String, Object> row : tops) {
                ClassStatVO.ProblemVO p = new ClassStatVO.ProblemVO();
                p.setRuleId(String.valueOf(row.get("ruleId")));
                p.setRuleName(String.valueOf(row.get("ruleName")));
                long cnt = toLong(row.get("cnt"));
                p.setCount((int) cnt);
                p.setRatio(scored == 0 ? 0D : round(cnt * 1.0 / scored, 3));
                vo.getTopProblems().add(p);
            }
        }
        return vo;
    }

    private static long toLong(Object v) {
        if (v == null) {
            return 0L;
        }
        if (v instanceof Number n) {
            return n.longValue();
        }
        return Long.parseLong(v.toString());
    }

    private static double toDouble(Object v) {
        if (v == null) {
            return 0D;
        }
        if (v instanceof Number n) {
            return n.doubleValue();
        }
        return Double.parseDouble(v.toString());
    }

    private static double round(double v, int scale) {
        double factor = Math.pow(10, scale);
        return Math.round(v * factor) / factor;
    }
}
