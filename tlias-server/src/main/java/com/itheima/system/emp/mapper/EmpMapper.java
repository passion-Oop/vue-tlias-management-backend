package com.itheima.system.emp.mapper;

import com.itheima.system.emp.entity.Emp;
import com.itheima.system.emp.dto.EmpPageQueryDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface EmpMapper {

//    ------------------------------------原始分页查询实现方式-------------------------------------
//    @Select("SELECT COUNT(*) FROM emp left join dept d on d.id = emp.dept_id")
//    public Long count();
//
//    @Select("SELECT e.*, d.name deptName FROM emp e left join dept d on d.id = e.dept_id " +
//            "ORDER BY e.update_time DESC limit #{start}, #{pageSize}")
//    public List<Emp> list(@Param("start") Integer start, @Param("pageSize") Integer pageSize);

//    @Select("SELECT e.*, d.name deptName FROM emp e left join dept d on d.id = e.dept_id " +
//            "WHERE e.name LIKE '%#{name}%' AND gender = #{gender} AND e.entry_date #{begin} between     " +
//            "ORDER BY e.update_time DESC")
//    public List<Emp> list(String name, Integer gender, LocalDate begin, LocalDate end);

    public List<Emp> list(EmpPageQueryDTO empPageQueryDTO);

    public List<Emp> findAll();

    public void insert(Emp emp);

    public void deleteByIds(@Param("ids") List<Integer> ids);

    public Emp getInfo(Integer id);

    public void updateById(Emp emp);

    public List<Map<String, Object>> countEmpJobData();

    public List<Map<String, Integer>> countEmpGenderData();

    Emp selectByUsernameAndPassword(Emp emp);
}
