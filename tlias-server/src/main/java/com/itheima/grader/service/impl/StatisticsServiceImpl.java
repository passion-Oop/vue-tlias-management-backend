package com.itheima.grader.service.impl;

import com.itheima.grader.service.StatisticsService;
import com.itheima.grader.vo.ClassStatVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 学情统计实现。
 *
 * <p>核心 SQL 在 StatisticsMapper.xml：
 * <pre>
 * SELECT rule_name, COUNT(*) cnt FROM rule_hit GROUP BY rule_id ORDER BY cnt DESC LIMIT 3
 * </pre>
 */
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    // TODO 廖子建：注入 StatisticsMapper

    @Override
    public ClassStatVO classStat(Long clazzId) {
        // TODO 廖子建：三条查询拼成一个 VO
        //   ① 均分：SELECT AVG(total_score) FROM report WHERE ...
        //   ② Top3 问题：GROUP BY rule_id ORDER BY COUNT(*) DESC LIMIT 3
        //   ③ 分数分布：按 60/70/80/90 分档计数
        return new ClassStatVO();
    }
}
