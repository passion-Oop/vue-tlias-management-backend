package com.itheima.system.clazz.service;

import com.itheima.system.clazz.entity.Clazz;
import com.itheima.system.clazz.dto.ClazzPageQueryDTO;
import com.itheima.common.result.PageResult;

import java.util.List;

public interface ClazzService {
    PageResult<Clazz> page(ClazzPageQueryDTO clazzPageQueryDTO);

    void save(Clazz clazz);

    Clazz getInfo(Integer id);

    void update(Clazz clazz);

    void delete(Integer id);

    List<Clazz> findAll();
}
