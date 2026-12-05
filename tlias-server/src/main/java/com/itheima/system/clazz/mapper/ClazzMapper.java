package com.itheima.system.clazz.mapper;

import com.itheima.system.clazz.entity.Clazz;
import com.itheima.system.clazz.dto.ClazzPageQueryDTO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface ClazzMapper {
    List<Map<String, Object>> countStudentData();

    List<Clazz> list(ClazzPageQueryDTO clazzPageQueryDTO);

    Long getClazzTotal();

    void insert(Clazz clazz);

    Clazz getById(Integer id);

    void update(Clazz clazz);

    void delete(Integer id);

    List<Clazz> findAll();
}
