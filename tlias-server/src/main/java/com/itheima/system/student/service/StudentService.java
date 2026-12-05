package com.itheima.system.student.service;

import com.itheima.system.clazz.entity.Clazz;
import com.itheima.common.result.PageResult;
import com.itheima.system.student.entity.Student;
import com.itheima.system.student.dto.StudentPageQueryDTO;


public interface StudentService {
    PageResult<Student> page(StudentPageQueryDTO studentPageQueryDTO);

    Student getById(Integer id);

    void save(Student student);

    void handleViolation(Integer id, Integer score);

    void update(Student student);
}
