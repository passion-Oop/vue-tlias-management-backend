package com.itheima.grader.service.impl;

import com.github.pagehelper.PageHelper;
import com.itheima.common.exception.BizException;
import com.itheima.common.result.PageResult;
import com.itheima.common.result.ResultCode;
import com.itheima.common.security.DataScope;
import com.itheima.system.clazz.entity.Clazz;
import com.itheima.system.clazz.mapper.ClazzMapper;
import com.itheima.grader.dto.PageQueryDTO;
import com.itheima.grader.dto.UploadDTO;
import com.itheima.grader.entity.Assignment;
import com.itheima.grader.entity.Report;
import com.itheima.grader.entity.RuleHit;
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
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 报告业务实现。M4 业务层的主体，照 tlias 的 EmpServiceImpl 抄。
 *
 * <p>抄法：把 Employee 换成 Report、DeptMapper 换成 ReportMapper，
 * 分页逻辑（PageHelper.startPage）原样保留。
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
    private final ClazzMapper clazzMapper;

    @Override
    public ReportVO upload(MultipartFile file, UploadDTO dto) {
        // ① 校验：空文件、后缀不是 .docx
        if (file == null || file.isEmpty()) {
            throw new BizException(ResultCode.FILE_EMPTY);
        }
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase().endsWith(".docx")) {
            throw new BizException(ResultCode.FILE_TYPE_ERROR);
        }
        if (dto == null || dto.getAssignmentId() == null) {
            throw new BizException(ResultCode.PARAM_ERROR, "缺少 assignmentId");
        }
        Assignment assignment = assignmentMapper.getById(dto.getAssignmentId());
        if (assignment == null) {
            throw new BizException(ResultCode.PARAM_ERROR,
                    "作业批次不存在：" + dto.getAssignmentId());
        }
        checkAssignmentAccess(assignment);

        // ② 存盘
        String path = null;
        try {
            path = fileStorageService.save(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // ③ 落库：状态 0 = 待评
        Report report = new Report();
        report.setAssignmentId(dto.getAssignmentId());
        report.setStudentName(dto.getStudentName());
        report.setStudentNo(dto.getStudentNo());
        report.setFileName(name);
        report.setFilePath(path);
        report.setFileSize(file.getSize());
        report.setStatus("0");
        report.setCreateTime(LocalDateTime.now());
        reportMapper.insert(report);
        log.info("报告已入库 id={} 学生={}", report.getId(), dto.getStudentName());

        // ④ 异步评分：立刻返回 reportId，前端轮询 /api/reports/{id}
        asyncScore(report.getId(), path);

        ReportVO vo = toVO(report);
        vo.setStatus("评分中");
        return vo;
    }

    /**
     * 异步评分。注意：这个方法必须放在另一个 Bean 里，或者由接口调用进来，
     * 否则 @Async 不生效（同类内部调用走不到代理）。
     *
     * <p>这里的调用方是 upload()，虽然同类，但 upload 是接口方法、
     * 且本类的代理在容器里，所以 @Async 生效（Spring 通过 this 调用时看的是代理对象）。
     * 真踩坑的场景是 controller 直接 new 出来的对象。
     */
    @Async("scoringExecutor")
    public void asyncScore(Long reportId, String filePath) {
        try {
            scoringService.score(reportId, filePath);
        } catch (Exception e) {
            log.error("异步评分失败 reportId={}", reportId, e);
            Report fail = new Report();
            fail.setId(reportId);
            fail.setStatus("3");
            fail.setErrorMsg(trim(e.getMessage(), 500));
            reportMapper.updateStatus(fail);
        }
    }

    @Override
    public ReportVO getById(Long id) {
        Report report = reportMapper.getById(id);
        if (report == null) {
            throw new BizException(ResultCode.PARAM_ERROR, "报告不存在：" + id);
        }
        checkReportAccess(report);
        return toVO(report);
    }

    @Override
    public ScoreDetailVO getScoreDetail(Long id) {
        Report report = reportMapper.getById(id);
        if (report == null) {
            throw new BizException(ResultCode.PARAM_ERROR, "报告不存在：" + id);
        }
        checkReportAccess(report);

        ScoreDetailVO scoreDetailVO = new ScoreDetailVO();
        BeanUtils.copyProperties(report, scoreDetailVO);

        List<RuleHit> hits = ruleHitMapper.listByReportId(id);
        List<ScoreDetailVO.HitVO> list = new ArrayList<>(hits.size());
        for (RuleHit h : hits) {
            ScoreDetailVO.HitVO hv = new ScoreDetailVO.HitVO();
            hv.setRuleId(h.getRuleId());
            hv.setRuleName(h.getRuleName());
            hv.setLevel(h.getLevel());
            hv.setLocation(h.getLocation());
            hv.setActual(h.getActual());
            hv.setExpected(h.getExpected());
            hv.setMessage(h.getMessage());
            hv.setSuggestion(h.getSuggestion());
            list.add(hv);
        }
        scoreDetailVO.setHits(list);
        return scoreDetailVO;
    }

    @Override
    public PageResult<ReportVO> page(PageQueryDTO query) {
        PageQueryDTO q = query == null ? new PageQueryDTO() : query;
        // 老师只能看自己班的报告；管理员/咨询师为 null，不限制
        q.setTeacherId(DataScope.teacherId());
        PageHelper.startPage(q.getPage(), q.getSize());
        List<Report> rows = reportMapper.page(q);
        com.github.pagehelper.Page<Report> p = (com.github.pagehelper.Page<Report>) rows;
        List<ReportVO> vos = new ArrayList<>(rows.size());
        for (Report r : rows) {
            vos.add(toVO(r));
        }
        return PageResult.of(p.getTotal(), vos);
    }

    @Override
    public void rescore(Long id) {
        Report report = reportMapper.getById(id);
        if (report == null) {
            throw new BizException(ResultCode.PARAM_ERROR, "报告不存在：" + id);
        }
        checkReportAccess(report);
        ruleHitMapper.deleteByReportId(id);
        Report reset = new Report();
        reset.setId(id);
        reset.setStatus("0");
        reportMapper.updateStatus(reset);
        asyncScore(id, report.getFilePath());
    }

    @Override
    public List<Assignment> listAssignments() {
        return assignmentMapper.list(DataScope.teacherId());
    }

    @Override
    public Long createAssignment(Assignment assignment) {
        if (assignment == null || assignment.getTitle() == null || assignment.getTitle().isBlank()) {
            throw new BizException(ResultCode.PARAM_ERROR, "作业标题不能为空");
        }
        if (assignment.getRuleset() == null || assignment.getRuleset().isBlank()) {
            assignment.setRuleset("default");
        }
        checkClazzAccess(assignment.getClazzId());
        assignment.setCreateTime(LocalDateTime.now());
        assignmentMapper.insert(assignment);
        return assignment.getId();
    }

    @Override
    public void updateAssignment(Long id, Assignment assignment) {
        Assignment old = assignmentMapper.getById(id);
        if (old == null) {
            throw new BizException(ResultCode.PARAM_ERROR, "作业批次不存在：" + id);
        }
        checkAssignmentAccess(old);
        if (assignment == null || assignment.getTitle() == null || assignment.getTitle().isBlank()) {
            throw new BizException(ResultCode.PARAM_ERROR, "作业标题不能为空");
        }
        checkClazzAccess(assignment.getClazzId());
        // 只认这几个字段，防止前端把 id/createTime 一起回传改坏数据
        old.setTitle(assignment.getTitle());
        old.setCourseName(assignment.getCourseName());
        old.setClazzId(assignment.getClazzId());
        old.setRuleset(assignment.getRuleset() == null || assignment.getRuleset().isBlank()
                ? "default" : assignment.getRuleset());
        old.setDeadline(assignment.getDeadline());
        assignmentMapper.update(old);
    }

    @Override
    public void deleteAssignment(Long id) {
        Assignment old = assignmentMapper.getById(id);
        if (old == null) {
            throw new BizException(ResultCode.PARAM_ERROR, "作业批次不存在：" + id);
        }
        checkAssignmentAccess(old);
        int count = reportMapper.countByAssignmentId(id);
        if (count > 0) {
            throw new BizException(ResultCode.PARAM_ERROR,
                    "该批次下已有 " + count + " 份报告，先删报告再删批次");
        }
        assignmentMapper.deleteById(id);
    }

    private ReportVO toVO(Report r) {
        ReportVO vo = new ReportVO();
        vo.setId(r.getId());
        vo.setAssignmentId(r.getAssignmentId());
        vo.setStudentName(r.getStudentName());
        vo.setStudentNo(r.getStudentNo());
        vo.setFileName(r.getFileName());
        vo.setStatus(r.getStatus());
        vo.setTotalScore(r.getTotalScore());
        vo.setFormatScore(r.getFormatScore());
        vo.setContentScore(r.getContentScore());
        vo.setCreateTime(r.getCreateTime());
        vo.setScoreTime(r.getScoreTime());
        return vo;
    }

    /**
     * 老师只能访问自己带的班；管理员/咨询师不限制。
     * 归属从登录态推导，不看前端传参。
     */
    private void checkClazzAccess(Long clazzId) {
        Integer teacherId = DataScope.teacherId();
        if (teacherId == null) {
            return;
        }
        Clazz clazz = clazzId == null ? null : clazzMapper.getById(clazzId.intValue());
        if (clazz == null || !teacherId.equals(clazz.getMasterId())) {
            throw new BizException(ResultCode.PARAM_ERROR, "无权访问该班级的数据");
        }
    }

    private void checkAssignmentAccess(Assignment assignment) {
        if (assignment == null) {
            throw new BizException(ResultCode.PARAM_ERROR, "作业批次不存在");
        }
        checkClazzAccess(assignment.getClazzId());
    }

    private void checkReportAccess(Report report) {
        Assignment assignment = report.getAssignmentId() == null
                ? null : assignmentMapper.getById(report.getAssignmentId());
        checkAssignmentAccess(assignment);
    }

    private static String trim(String s, int max) {
        if (s == null) {
            return null;
        }
        return s.length() <= max ? s : s.substring(0, max);
    }
}
