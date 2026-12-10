package com.itheima.system.emp.service;

import com.itheima.system.emp.entity.Emp;
import com.itheima.system.emp.dto.EmpPageQueryDTO;
import com.itheima.system.auth.vo.LoginVO;
import com.itheima.common.result.PageResult;

import java.util.List;


public interface EmpService {
    /**
     * 分页查询
     *
     * @return 结果封装
     */
    PageResult<Emp> page(EmpPageQueryDTO empPageQueryDTO);

    /**
     * 查询所有员工（下拉列表用）
     */
    List<Emp> findAll();


    void save(Emp emp);

    void delete(List<Integer> ids);

    Emp getInfo(Integer id);

    void update(Emp emp);

    LoginVO login(Emp emp);
}
