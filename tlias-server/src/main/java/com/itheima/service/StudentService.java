package com.itheima.service;

import com.itheima.entity.Clazz;
import com.itheima.result.PageResult;
import com.itheima.entity.Student;
import com.itheima.dto.StudentPageQueryDTO;


public interface StudentService {
    PageResult<Student> page(StudentPageQueryDTO studentPageQueryDTO);

    Student getById(Integer id);

    void save(Student student);

    void handleViolation(Integer id, Integer score);

    void update(Student student);
}
