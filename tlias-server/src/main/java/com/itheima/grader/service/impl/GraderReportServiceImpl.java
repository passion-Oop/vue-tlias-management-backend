package com.itheima.grader.service.impl;

import com.itheima.common.exception.BizException;
import com.itheima.common.result.PageResult;
import com.itheima.common.result.ResultCode;
import com.itheima.grader.dto.PageQueryDTO;
import com.itheima.grader.dto.UploadDTO;
import com.itheima.grader.entity.Assignment;
import com.itheima.grader.entity.Report;
import com.itheima.grader.mapper.AssignmentMapper;
import com.itheima.grader.mapper.ReportMapper;
import com.itheima.grader.mapper.RuleHitMapper;
import com.itheima.grader.service.FileStorageService;
import com.itheima.grader.service.GraderReportService;
import com.itheima.grader.service.ScoringService;
import com.itheima.grader.vo.ReportVO;
import com.itheima.grader.vo.ScoreDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 报告业务实现（骨架）。
 *
 * <p>方法体留空，按每个方法的 TODO 自己实现。目标：
 * <ul>
 *   <li>上传：校验 → 落盘 → 入库（status=0）→ 异步评分 → 立刻返回</li>
 *   <li>查询：详情 / 命中明细 / 分页</li>
 *   <li>重评：清空旧命中 → 状态重置 → 再跑一次</li>
 *   <li>作业批次：列表 / 新建 / 修改 / 删除（仅空批次可删）</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GraderReportServiceImpl implements GraderReportService {

    private final ScoringService scoringService;
    private final FileStorageService fileStorageService;
    private final ReportMapper reportMapper;
    private final AssignmentMapper assignmentMapper;
    private final RuleHitMapper ruleHitMapper;

    @Override
    @Transactional
    public ReportVO upload(MultipartFile multipartFile, UploadDTO uploadDTO) {

        throw new UnsupportedOperationException("TODO: 实现 upload");
    }

    /**
     * 异步评分入口（骨架）。
     *
     * <p>提示：{@code @Async} 只有通过 Spring 代理调用才生效，同类内部 this 调用不会异步。
     * 评分失败时把 report.status 改成 "3"，并把异常信息截断后写入 errorMsg。
     */
    @Async("scoringExecutor")
    public void asyncScore(Long reportId, String filePath) {
        ScoreDetailVO scoreDetailVO = scoringService.score(reportId, filePath);
        // TODO 调 scoringService.score(reportId, filePath)
        // TODO catch 异常：updateStatus(status="3", errorMsg 截断 500 字)
        throw new UnsupportedOperationException("TODO: 实现 asyncScore");
    }

    @Override
    public ReportVO getById(Long id) {
        // TODO reportMapper.getById(id)
        // TODO 不存在 → BizException(ResultCode.PARAM_ERROR, "报告不存在：" + id)
        // TODO 转 ReportVO 返回
        throw new UnsupportedOperationException("TODO: 实现 getById");
    }

    @Override
    public ScoreDetailVO getScoreDetail(Long id) {
        // TODO 先查 report，不存在抛错
        // TODO Report 属性拷到 ScoreDetailVO（BeanUtils.copyProperties 可用）
        // TODO ruleHitMapper.listByReportId(id) → 逐条转 ScoreDetailVO.HitVO
        // TODO 把 hits 放回 ScoreDetailVO 返回
        throw new UnsupportedOperationException("TODO: 实现 getScoreDetail");
    }

    @Override
    public PageResult<ReportVO> page(PageQueryDTO query) {
        // TODO query 为 null 时给默认值，避免 NPE
        // TODO PageHelper.startPage(page, size)
        // TODO reportMapper.page(query)，强转 Page<Report> 取 total
        // TODO 逐条转 ReportVO，return PageResult.of(total, vos)
        throw new UnsupportedOperationException("TODO: 实现 page");
    }

    @Override
    public void rescore(Long id) {
        // TODO 查 report，不存在抛错
        // TODO ruleHitMapper.deleteByReportId(id)
        // TODO status 重置为 "0" 并更新
        // TODO 再次 asyncScore(id, report.getFilePath())
        throw new UnsupportedOperationException("TODO: 实现 rescore");
    }

    @Override
    public List<Assignment> listAssignments() {
        // TODO assignmentMapper.list()
        throw new UnsupportedOperationException("TODO: 实现 listAssignments");
    }

    @Override
    public Long createAssignment(Assignment assignment) {
        // TODO 校验 title 非空
        // TODO ruleset 为空时默认 "default"
        // TODO createTime=now，insert，返回生成的主键 id
        throw new UnsupportedOperationException("TODO: 实现 createAssignment");
    }

    @Override
    public void updateAssignment(Long id, Assignment assignment) {
        // TODO 先查旧记录，不存在抛错；再校验 title
        // TODO 只更新 title / courseName / clazzId / ruleset / deadline，
        //      不要用前端回传的 id / createTime 覆盖旧值
        throw new UnsupportedOperationException("TODO: 实现 updateAssignment");
    }

    @Override
    public void deleteAssignment(Long id) {
        // TODO 查批次，不存在抛错
        // TODO reportMapper.countByAssignmentId(id) > 0 → 拒绝删除，提示先删报告
        // TODO assignmentMapper.deleteById(id)
        throw new UnsupportedOperationException("TODO: 实现 deleteAssignment");
    }
}
