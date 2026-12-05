package com.itheima.system.clazz.controller;

import com.itheima.system.clazz.dto.ClazzPageQueryDTO;
import com.itheima.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/clazzs")
public class ClazzController {

    @GetMapping
    public Result page(ClazzPageQueryDTO clazzPageQueryDTO){
        log.info("分页查询: {}", clazzPageQueryDTO.toString());
        return  Result.success();
    }
}
