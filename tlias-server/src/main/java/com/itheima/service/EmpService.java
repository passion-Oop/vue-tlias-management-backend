package com.itheima.service;

import com.itheima.entity.Emp;
import com.itheima.dto.EmpPageQueryDTO;
import com.itheima.vo.LoginVO;
import com.itheima.result.PageResult;

import java.util.List;


public interface EmpService {
    /**
     * 分页查询
     * @param page 页码
     * @param pageSize 每页记录数
     * @return 结果封装
     */
    PageResult<Emp> page(EmpPageQueryDTO empPageQueryDTO);


    void save(Emp emp);

    void delete(List<Integer> ids);

    Emp getInfo(Integer id);

    void update(Emp emp);

    LoginVO login(Emp emp);
}
