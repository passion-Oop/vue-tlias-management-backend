package com.itheima.grader.controller;

import com.itheima.common.enums.Role;
import com.itheima.common.result.Result;
import com.itheima.common.result.ResultCode;
import com.itheima.common.security.RequireRole;
import com.itheima.grader.service.RuleService;
import com.itheima.grader.vo.RuleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 规则清单接口（契约 #6）。
 *
 * <p>这个接口的意义不只是给前端看：它证明"规则是可配置的"——
 * 换一门课只改 rules.yaml，接口返回的清单跟着变，代码一行不动。
 */
@RestController
@RequireRole(Role.ADMIN)
@RequestMapping("/rules")
@RequiredArgsConstructor
public class GraderRuleController {

    private final RuleService ruleService;

    @GetMapping
    public Result<List<RuleVO>> list() {
        return Result.success(ResultCode.SUCCESS, ruleService.listAll());
    }
}

