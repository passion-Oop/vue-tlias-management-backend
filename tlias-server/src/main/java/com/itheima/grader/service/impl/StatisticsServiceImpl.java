package com.itheima.grader.service.impl;

import com.itheima.grader.mapper.StatisticsMapper;
import com.itheima.grader.service.StatisticsService;
import com.itheima.grader.vo.ClassStatVO;
import com.itheima.system.clazz.mapper.ClazzMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 学情统计实现（骨架）。
 *
 * <p>三条 SQL 已在 StatisticsMapper.xml：summary / distribution / topProblems。
 * 这里只做拼装与口径换算：班级名、学生数、均分、及格率、五档分布、Top5 问题及占比。
 */
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    /** 五个分数档，顺序固定；SQL 没返回的档位要补 0，避免前端图表跳档 */
    private static final String[] BUCKETS = {"90以上", "80-89", "70-79", "60-69", "60以下"};

    private final StatisticsMapper statisticsMapper;
    private final ClazzMapper clazzMapper;

    @Override
    public ClassStatVO classStat(Long clazzId) {
        // TODO 班级名：clazzMapper.getById(clazzId.intValue())
        // TODO 学生数：statisticsMapper.countStudents(clazzId)
        // TODO 汇总：summary(clazzId) → scoredCount / passCount / avgScore，算及格率
        // TODO 分布：先用 BUCKETS 初始化 LinkedHashMap（全 0），再填 distribution(clazzId)
        // TODO Top5：topProblems(clazzId, 5)，每条算占比 = count / scoredCount
        throw new UnsupportedOperationException("TODO: 实现 classStat");
    }
}
