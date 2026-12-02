package com.itheima.grader.controller;

import com.itheima.grader.common.Result;
import com.itheima.grader.entity.Assignment;
import com.itheima.grader.service.GraderReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 作业批次接口：一次作业 = 一个 assignment，下面挂 N 份 report。
 */
@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class GraderAssignmentController {

    private final GraderReportService reportService;

    @GetMapping
    public Result<List<Assignment>> list() {
        return Result.success(reportService.listAssignments());
    }

    @PostMapping
    public Result<Long> create(@RequestBody Assignment assignment) {
        return Result.success(reportService.createAssignment(assignment));
    }
}
