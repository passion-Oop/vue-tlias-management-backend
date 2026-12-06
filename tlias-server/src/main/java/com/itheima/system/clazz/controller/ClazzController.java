package com.itheima.system.clazz.controller;

import com.itheima.common.result.PageResult;
import com.itheima.system.clazz.dto.ClazzPageQueryDTO;
import com.itheima.common.result.Result;
import com.itheima.system.clazz.entity.Clazz;
import com.itheima.system.clazz.service.ClazzService;
import com.itheima.system.report.vo.ClazzOptionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/clazzs")
public class ClazzController {
    @Autowired
    ClazzService clazzService;

    @GetMapping
    public Result<PageResult<Clazz>> page(ClazzPageQueryDTO clazzPageQueryDTO){
        log.info("分页查询: {}", clazzPageQueryDTO.toString());
        return  Result.success(clazzService.page(clazzPageQueryDTO));
    }

    @GetMapping("/{id}")
    public Result<Clazz> getById(@PathVariable Integer id) {
        log.info("根据id查询班级: {}", id);
        return Result.success(clazzService.getInfo(id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Integer id) {
        log.info("根据id删除班级: {}", id);
        clazzService.delete(id);
        return Result.success();
    }


}
