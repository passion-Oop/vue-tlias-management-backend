package com.itheima.grader.mapper;

import com.itheima.grader.dto.PageQueryDTO;
import com.itheima.grader.entity.Report;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ReportMapper {

    void insert(Report report);

    Report getById(Long id);

    /** 分页查询，PageHelper 自动拼 limit */
    List<Report> page(PageQueryDTO query);

    /** 改状态（评分中 / 失败） */
    void updateStatus(Report report);

    /** 写分数 */
    void updateScore(Report report);

    /** 某个批次下已有多少份报告（删批次前拦一道） */
    int countByAssignmentId(Long assignmentId);
}
