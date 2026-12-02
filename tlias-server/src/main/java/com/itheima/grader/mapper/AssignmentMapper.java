package com.itheima.grader.mapper;

import com.itheima.grader.entity.Assignment;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AssignmentMapper {

    List<Assignment> list();

    Assignment getById(Long id);

    void insert(Assignment assignment);
}
