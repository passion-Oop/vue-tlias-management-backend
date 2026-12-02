package com.itheima.grader.service;

import com.itheima.grader.vo.ClassStatVO;

/**
 * 学情统计。
 *
 * <p>核心 SQL 只有一条：按 rule_id 分组计数，取 Top N。
 * 它证明的不只是"会写 SQL"，是"系统能告诉老师下一步该讲什么"。
 */
public interface StatisticsService {

    ClassStatVO classStat(Long clazzId);
}
