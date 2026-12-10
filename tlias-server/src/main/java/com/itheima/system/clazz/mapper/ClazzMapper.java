package com.itheima.system.clazz.mapper;

import com.itheima.system.clazz.entity.Clazz;
import com.itheima.system.clazz.dto.ClazzPageQueryDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ClazzMapper {
    List<Map<String, Object>> countStudentData();

    List<Clazz> list(ClazzPageQueryDTO clazzPageQueryDTO);

    Long getClazzTotal();

    void insert(Clazz clazz);

    Clazz getById(Integer id);

    /** 带数据范围查询：teacherId 非空时只返回该老师带的班 */
    Clazz getByIdScoped(@Param("id") Integer id, @Param("teacherId") Integer teacherId);

    void update(Clazz clazz);

    void delete(Integer id);

    /** 下拉列表；teacherId 非空时只返回该老师带的班 */
    List<Clazz> findAll(@Param("teacherId") Integer teacherId);
}
