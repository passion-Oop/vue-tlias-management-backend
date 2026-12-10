package com.itheima.system.student.service;

import com.itheima.common.result.PageResult;
import com.itheima.system.student.entity.Student;
import com.itheima.system.student.dto.StudentPageQueryDTO;
import com.itheima.system.student.vo.StudentVO;


public interface StudentService {
    PageResult<StudentVO> page(StudentPageQueryDTO studentPageQueryDTO);

    Student getById(Integer id);

    void save(Student student);

    void handleViolation(Integer id, Integer score);

    void update(Student student);
}
