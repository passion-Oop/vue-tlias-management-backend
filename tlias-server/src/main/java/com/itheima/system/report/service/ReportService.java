package com.itheima.system.report.service;

import com.itheima.system.report.vo.ClazzOptionVO;
import com.itheima.system.report.vo.JobOptionVO;

import java.util.List;
import java.util.Map;

public interface ReportService {

    public JobOptionVO getEmpJobData();

    public List<Map<String, Integer>> getEmpGenderData();

    List<Map<String, Integer>> getStudentDegreeData();

    ClazzOptionVO getStudentCountData();
}
