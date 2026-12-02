package com.itheima.service;

import com.itheima.vo.ClazzOptionVO;
import com.itheima.vo.JobOptionVO;

import java.util.List;
import java.util.Map;

public interface ReportService {

    public JobOptionVO getEmpJobData();

    public List<Map<String, Integer>> getEmpGenderData();

    List<Map<String, Integer>> getStudentDegreeData();

    ClazzOptionVO getStudentCountData();
}
