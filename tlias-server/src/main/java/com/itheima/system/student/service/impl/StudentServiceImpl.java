package com.itheima.system.student.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.itheima.system.student.mapper.StudentMapper;
import com.itheima.common.result.PageResult;
import com.itheima.system.student.entity.Student;
import com.itheima.system.student.dto.StudentPageQueryDTO;
import com.itheima.system.student.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;


@Service
public class StudentServiceImpl implements StudentService {

    @Autowired
    private StudentMapper studentMapper;


    @Override
    public PageResult<Student> page(StudentPageQueryDTO studentPageQueryDTO) {
        PageHelper.startPage(studentPageQueryDTO.getPage(), studentPageQueryDTO.getPageSize());
        Page<Student> studentPage = (Page<Student>) studentMapper.list(studentPageQueryDTO);
        return new PageResult<>(studentPage.getTotal(), studentPage.getResult());
    }

    @Override
    public Student getById(Integer id) {
        return studentMapper.getById(id);
    }

    @Override
    public void save(Student student) {
        student.setUpdateTime(LocalDateTime.now());
        student.setCreateTime(LocalDateTime.now());
        studentMapper.add(student);
    }

    @Override
    public void update(Student student) {
        student.setUpdateTime(LocalDateTime.now());
        studentMapper.update(student);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handleViolation(Integer id, Integer score) {
        Student student = studentMapper.getById(id);
        Short violationCount = student.getViolationCount();
        Short violationScore = student.getViolationScore();
        student.setViolationCount(++violationCount);
        student.setViolationScore((short) (violationScore + score));
        student.setUpdateTime(LocalDateTime.now());
        studentMapper.update(student);
    }


}
