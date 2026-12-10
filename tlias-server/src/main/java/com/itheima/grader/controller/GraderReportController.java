package com.itheima.grader.controller;

import com.itheima.common.enums.Role;
import com.itheima.common.result.PageResult;
import com.itheima.common.result.Result;
import com.itheima.common.result.ResultCode;
import com.itheima.common.security.RequireRole;
import com.itheima.grader.dto.PageQueryDTO;
import com.itheima.grader.dto.UploadDTO;
import com.itheima.grader.service.GraderReportService;
import com.itheima.grader.vo.ReportVO;
import com.itheima.grader.vo.ScoreDetailVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 报告接口。只做参数校验与转发，不写任何业务逻辑。
 *
 * <p>对应接口契约 #1/#2/#3/#4。
 */
@RestController
@RequireRole({Role.ADMIN, Role.TEACHER})
@RequestMapping("/reports")
@RequiredArgsConstructor
public class GraderReportController {

    private final GraderReportService reportService;

    /** #1 上传：立刻返回 reportId，评分在后台跑 */
    @PostMapping("/upload")
    public Result<ReportVO> upload(@RequestParam("file") MultipartFile file, UploadDTO dto) {
        return Result.success(ResultCode.SUCCESS, reportService.upload(file, dto));
    }

    /** #2 查状态与分数（前端轮询这个） */
    @GetMapping("/{id}")
    public Result<ReportVO> get(@PathVariable Long id) {
        return Result.success(ResultCode.SUCCESS, reportService.getById(id));
    }

    /** #3 查问题清单（rule_hit） */
    @GetMapping("/{id}/hits")
    public Result<ScoreDetailVO> hits(@PathVariable Long id) {
        return Result.success(ResultCode.SUCCESS, reportService.getScoreDetail(id));
    }

    /** #4 分页列表 */
    @GetMapping("/page")
    public Result<PageResult<ReportVO>> page(PageQueryDTO query) {
        return Result.success(ResultCode.SUCCESS, reportService.page(query));
    }

    /** 重评：演示"学生改完再交一次"用 */
    @PostMapping("/{id}/rescore")
    public Result<Void> rescore(@PathVariable Long id) {
        reportService.rescore(id);
        return Result.success(ResultCode.SUCCESS, null);
    }
}


