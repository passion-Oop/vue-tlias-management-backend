package com.itheima.system.report.service.impl;

import com.itheima.system.clazz.mapper.ClazzMapper;
import com.itheima.system.student.mapper.StudentMapper;
import com.itheima.system.emp.mapper.EmpMapper;
import com.itheima.system.report.vo.ClazzOptionVO;
import com.itheima.system.report.vo.JobOptionVO;
import com.itheima.system.report.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    private EmpMapper empMapper;
    @Autowired
    private StudentMapper studentMapper;
    @Autowired
    private ClazzMapper clazzMapper;

    @Override
    public JobOptionVO getEmpJobData() {
        List<Map<String, Object>> countEmpJobData = empMapper.countEmpJobData();
        List<Object> dataList = countEmpJobData.stream().map(stringObjectMap -> stringObjectMap.get("total")).toList();
        List<Object> jobList = countEmpJobData.stream().map(stringObjectMap -> stringObjectMap.get("pos")).toList();
        return new JobOptionVO(jobList, dataList);
    }

    @Override
    public List<Map<String, Integer>> getEmpGenderData() {
        return empMapper.countEmpGenderData();
    }

    @Override
    public List<Map<String,Integer>> getStudentDegreeData() {
        return studentMapper.countStudentDegreeData();
    }
    public ClazzOptionVO getStudentCountData() {
        List<Map<String, Object>> countStudentData = clazzMapper.countStudentData();
        List<Object> clazzList = countStudentData.stream().map(stringObjectMap -> stringObjectMap.get("name")).toList();
        List<Object> dataList = countStudentData.stream().map(stringObjectMap -> stringObjectMap.get("value")).toList();
        return new ClazzOptionVO(clazzList, dataList);
    }
}
