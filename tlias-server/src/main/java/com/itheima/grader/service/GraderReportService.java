package com.itheima.grader.service;

import com.itheima.grader.common.PageResult;
import com.itheima.grader.dto.PageQueryDTO;
import com.itheima.grader.dto.UploadDTO;
import com.itheima.grader.entity.Assignment;
import com.itheima.grader.vo.ReportVO;
import com.itheima.grader.vo.ScoreDetailVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 报告业务：上传、查询、重评。
 *
 * <p>tlias 的 EmpService 可以照抄：参数从 Employee 换成 MultipartFile + DTO。
 */
public interface GraderReportService {

    /** 上传：存文件 → 建 report 记录（状态=待评）→ 异步触发评分 → 立刻返回 */
    ReportVO upload(MultipartFile file, UploadDTO dto);

    ReportVO getById(Long id);

    ScoreDetailVO getScoreDetail(Long id);

    PageResult<ReportVO> page(PageQueryDTO query);

    void rescore(Long id);

    List<Assignment> listAssignments();

    Long createAssignment(Assignment assignment);
}
