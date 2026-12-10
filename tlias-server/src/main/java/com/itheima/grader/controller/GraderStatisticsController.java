package com.itheima.grader.controller;

import com.itheima.common.enums.Role;
import com.itheima.common.result.Result;
import com.itheima.common.result.ResultCode;
import com.itheima.common.security.RequireRole;
import com.itheima.grader.service.StatisticsService;
import com.itheima.grader.vo.ClassStatVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 班级学情接口（契约 #5）。老师最关心的不是单个学生，是"全班栽在哪"。
 */
@RestController
@RequireRole({Role.ADMIN, Role.TEACHER, Role.VIEWER})
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class GraderStatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/class/{clazzId}")
    public Result<ClassStatVO> classStat(@PathVariable Long clazzId) {
        return Result.success(ResultCode.SUCCESS, statisticsService.classStat(clazzId));
    }
}

