package com.itheima.service;

import com.itheima.entity.Clazz;
import com.itheima.dto.ClazzPageQueryDTO;
import com.itheima.result.PageResult;

import java.util.List;

public interface ClazzService {
    PageResult<Clazz> page(ClazzPageQueryDTO clazzPageQueryDTO);

    void save(Clazz clazz);

    Clazz getInfo(Integer id);

    void update(Clazz clazz);

    void delete(Integer id);

    List<Clazz> findAll();
}
