package com.itheima.grader.service.impl;

import com.itheima.grader.engine.RuleLoader;
import com.itheima.grader.service.RuleService;
import com.itheima.grader.vo.RuleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 规则清单服务：直接读 RuleLoader 里已加载的定义，不查库。
 */
@Service
@RequiredArgsConstructor
public class RuleServiceImpl implements RuleService {

    private final RuleLoader ruleLoader;

    @Override
    public List<RuleVO> listAll() {
        return ruleLoader.getAll().stream().map(d -> {
            RuleVO vo = new RuleVO();
            vo.setId(d.getId());
            vo.setName(d.getName());
            vo.setChecker(d.getChecker());
            vo.setLevel(d.getLevel());
            vo.setWeight(d.getWeight());
            vo.setMessage(d.getMessage());
            vo.setSuggestion(d.getSuggestion());
            vo.setBasis(d.getBasis());
            return vo;
        }).toList();
    }
}
