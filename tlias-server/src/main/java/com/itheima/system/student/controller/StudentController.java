package com.itheima.system.student.controller;

import com.itheima.system.log.annotation.LogOperation;
import com.itheima.system.student.dto.StudentPageQueryDTO;
import com.itheima.system.student.entity.Student;
import com.itheima.common.result.PageResult;
import com.itheima.common.result.Result;
import com.itheima.system.student.service.StudentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @GetMapping
    public Result<PageResult<Student>> page(StudentPageQueryDTO studentPageQueryDTO){
        log.info("分页查询: {}", studentPageQueryDTO);
        PageResult<Student> pageResult = studentService.page(studentPageQueryDTO);
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    public Result<Student> getById(@PathVariable Integer id){
        log.info("根据id查询：{}", id);
        Student studentServiceById = studentService.getById(id);
        return Result.success(studentServiceById);
    }

    @LogOperation
    @PostMapping
    public Result<Void> save(@RequestBody Student student){
        log.info("添加员工”{}", student);
        studentService.save(student);
        return Result.success();
    }

    @LogOperation
    @PutMapping
    public Result<Void> putInfo(@RequestBody Student student){
        log.info("修改学生：{}", student);
        studentService.update(student);
        return Result.success();
    }

    @LogOperation
    @PutMapping("/violation/{id}/{score}")
    public Result<Void> handleViolation(@PathVariable Integer id,@PathVariable Integer score){
        log.info("违纪处理：{}, {}", id, score);
        studentService.handleViolation(id, score);
        return Result.success();
    }
}
