package com.itheima.grader.controller;

import com.itheima.common.enums.Role;
import com.itheima.common.result.Result;
import com.itheima.common.result.ResultCode;
import com.itheima.common.security.RequireRole;
import com.itheima.grader.entity.Assignment;
import com.itheima.grader.service.GraderReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 作业批次接口：一次作业 = 一个 assignment，下面挂 N 份 report。
 */
@RestController
@RequestMapping("/assignments")
@RequiredArgsConstructor
public class GraderAssignmentController {

    private final GraderReportService reportService;

    @RequireRole({Role.ADMIN, Role.TEACHER, Role.VIEWER})
    @GetMapping
    public Result<List<Assignment>> list() {
        return Result.success(ResultCode.SUCCESS, reportService.listAssignments());
    }

    @RequireRole({Role.ADMIN, Role.TEACHER})
    @PostMapping
    public Result<Long> create(@RequestBody Assignment assignment) {
        return Result.success(ResultCode.SUCCESS, reportService.createAssignment(assignment));
    }

    @RequireRole({Role.ADMIN, Role.TEACHER})
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Assignment assignment) {
        reportService.updateAssignment(id, assignment);
        return Result.success(ResultCode.SUCCESS, null);
    }

    @RequireRole({Role.ADMIN, Role.TEACHER})
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        reportService.deleteAssignment(id);
        return Result.success(ResultCode.SUCCESS, null);
    }
}

