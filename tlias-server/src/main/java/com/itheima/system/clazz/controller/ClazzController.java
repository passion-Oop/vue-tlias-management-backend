package com.itheima.system.clazz.controller;

import com.itheima.common.result.PageResult;
import com.itheima.system.clazz.dto.ClazzPageQueryDTO;
import com.itheima.common.enums.Role;
import com.itheima.common.result.Result;
import com.itheima.common.security.RequireRole;
import com.itheima.system.clazz.entity.Clazz;
import com.itheima.system.clazz.service.ClazzService;
import com.itheima.system.report.vo.ClazzOptionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/clazzs")
public class ClazzController {
    @Autowired
    ClazzService clazzService;

    @RequireRole({Role.ADMIN, Role.TEACHER, Role.VIEWER})
    @GetMapping
    public Result<PageResult<Clazz>> page(ClazzPageQueryDTO clazzPageQueryDTO){
        log.info("分页查询: {}", clazzPageQueryDTO.toString());
        return  Result.success(clazzService.page(clazzPageQueryDTO));
    }

    /**
     * 查询所有班级（下拉列表用）
     */
    @RequireRole({Role.ADMIN, Role.TEACHER, Role.VIEWER})
    @GetMapping("/list")
    public Result<List<Clazz>> findAll() {
        log.info("查询所有班级");
        return Result.success(clazzService.findAll());
    }

    @RequireRole({Role.ADMIN, Role.TEACHER, Role.VIEWER})
    @GetMapping("/{id}")
    public Result<Clazz> getById(@PathVariable Integer id) {
        log.info("根据id查询班级: {}", id);
        return Result.success(clazzService.getInfo(id));
    }

    @RequireRole(Role.ADMIN)
    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Integer id) {
        log.info("根据id删除班级: {}", id);
        clazzService.delete(id);
        return Result.success();
    }


}
