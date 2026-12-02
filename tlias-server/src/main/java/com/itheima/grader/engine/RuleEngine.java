package com.itheima.grader.engine;

import com.itheima.grader.engine.checker.AbstractChecker;
import com.itheima.grader.parser.DocumentModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 规则引擎：遍历所有规则定义，分派给对应检查器执行。
 *
 * <p><b>关键设计：单条规则异常不影响其他规则</b>。
 * 学生文档格式千奇百怪，某条检查器可能因为空值抛异常——
 * 如果整批中断，一份文档只能报出一个错，学生改一轮再来还是错。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RuleEngine {

    private final RuleLoader ruleLoader;
    private final List<AbstractChecker> checkers;

    /** checker 名 → 检查器实例 */
    private Map<String, AbstractChecker> checkerMap;

    private Map<String, AbstractChecker> map() {
        if (checkerMap == null) {
            checkerMap = checkers.stream()
                    .collect(Collectors.toMap(AbstractChecker::type, Function.identity()));
            log.info("检查器注册完成: {}", checkerMap.keySet());
        }
        return checkerMap;
    }

    /**
     * 跑全部规则。
     *
     * @return 只返回<b>未通过</b>的结果（通过的没必要传）
     */
    public List<RuleResult> run(DocumentModel doc) {
        List<RuleResult> out = new ArrayList<>();
        for (RuleDefinition def : ruleLoader.getAll()) {
            AbstractChecker checker = map().get(def.getChecker());
            if (checker == null) {
                log.warn("规则 {} 指定的检查器 {} 不存在，已跳过", def.getId(), def.getChecker());
                continue;
            }
            try {
                List<RuleResult> rs = checker.check(new RuleContext(doc, def));
                if (rs != null) {
                    rs.stream().filter(r -> !r.isPassed()).forEach(out::add);
                }
            } catch (Exception e) {
                // 隔离：一条规则炸了，别的规则照跑
                log.error("规则 {} 执行异常，已跳过", def.getId(), e);
            }
        }
        return out;
    }
}
