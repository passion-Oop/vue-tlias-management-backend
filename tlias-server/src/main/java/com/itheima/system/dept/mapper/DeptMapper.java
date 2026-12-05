package com.itheima.system.dept.mapper;

import com.itheima.system.dept.entity.Dept;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface  DeptMapper {
//    @Results({
//            @Result(column = "update_time", property = "updateTime"),
//            @Result(column = "create_time", property = "createTime")
//    })
//    @Select("SELECT id, name, create_time createTime, update_time updateTime FROM dept ORDER BY update_time DESC")

    @Select("SELECT * FROM dept ORDER BY update_time DESC")
    List<Dept> findAll();

    @Delete("DELETE FROM dept WHERE id = #{id}")
    void deleteById(Integer id);

    @Insert("INSERT INTO dept(name, create_time, update_time) VALUE (#{name}, #{createTime}, #{updateTime})")
    void insert(Dept dept);

    @Select("SELECT id, name, create_time, update_time FROM dept WHERE id = #{id}")
    Dept getById(Integer id);

    @Update("UPDATE dept SET name = #{name}, update_time = #{updateTime} WHERE id = #{id}")
    void update(Dept dept);
}
