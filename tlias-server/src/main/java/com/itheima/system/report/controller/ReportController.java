package com.itheima.system.report.controller;

import com.itheima.common.enums.Role;
import com.itheima.system.report.vo.ClazzOptionVO;
import com.itheima.system.report.vo.JobOptionVO;
import com.itheima.common.result.Result;
import com.itheima.common.security.RequireRole;
import com.itheima.system.report.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RequireRole({Role.ADMIN, Role.TEACHER, Role.VIEWER})
@RestController
@RequestMapping("/report")
public class ReportController {
    @Autowired
    private ReportService reportService;

    @GetMapping("/empJobData")
    public Result<JobOptionVO> getEmpJobData(){
        JobOptionVO empJobData = reportService.getEmpJobData();
        log.info("执行职位统计操作");
        return Result.success(empJobData);
    }

    @GetMapping("/empGenderData")
    public Result<List<Map<String, Integer>>> getGenderData(){
        List<Map<String, Integer>> empGenderData = reportService.getEmpGenderData();
        log.info("执行性别统计操作");
        return Result.success(empGenderData);
    }

    @GetMapping("/studentDegreeData")
    public Result<List<Map<String, Integer>>> getStudentDegreeData(){
        List<Map<String, Integer>> studentDegreeData = reportService.getStudentDegreeData();
        log.info("学历统计:{}", studentDegreeData);
        return Result.success(studentDegreeData);
    }

    @GetMapping("/studentCountData")
    public Result<ClazzOptionVO> getStudentCountData(){
        log.info("班级人数统计");
        ClazzOptionVO studentCountData = reportService.getStudentCountData();
        return Result.success(studentCountData);
    }
}
