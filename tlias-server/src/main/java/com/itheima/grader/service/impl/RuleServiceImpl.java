package com.itheima.grader.service.impl;

import com.itheima.grader.engine.RuleLoader;
import com.itheima.grader.service.RuleService;
import com.itheima.grader.vo.RuleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 规则清单服务（骨架）。
 *
 * <p>规则来自 RuleLoader（启动时读取 rules.yaml），不查库。
 * 把 RuleDefinition 转成前端需要的 RuleVO。
 */
@Service
@RequiredArgsConstructor
public class RuleServiceImpl implements RuleService {

    private final RuleLoader ruleLoader;

    @Override
    public List<RuleVO> listAll() {
        // TODO ruleLoader.getAll()
        // TODO 逐条转 RuleVO：id / name / checker / level / weight / message / suggestion / basis
        throw new UnsupportedOperationException("TODO: 实现 listAll");
    }
}
