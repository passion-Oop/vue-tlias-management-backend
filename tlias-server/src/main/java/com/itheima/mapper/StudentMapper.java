package com.itheima.mapper;

import com.itheima.entity.Student;
import com.itheima.dto.StudentPageQueryDTO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface StudentMapper {
    List<Map<String, Integer>> countStudentDegreeData();

    List<Student> list(StudentPageQueryDTO studentPageQueryDTO);

    Student getById(Integer id);

    void add(Student clazz);

    void update(Student student);
}
