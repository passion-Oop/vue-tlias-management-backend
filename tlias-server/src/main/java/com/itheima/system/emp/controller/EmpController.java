package com.itheima.system.emp.controller;

import com.itheima.system.log.annotation.LogOperation;
import com.itheima.system.emp.entity.Emp;
import com.itheima.system.emp.dto.EmpPageQueryDTO;
import com.itheima.common.enums.Role;
import com.itheima.common.result.PageResult;
import com.itheima.common.result.Result;
import com.itheima.common.security.RequireRole;
import com.itheima.system.emp.service.EmpService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


import java.util.List;

/**
 * 员工管理Controller
 */

@Slf4j
@RequireRole(Role.ADMIN)
@RestController
@RequestMapping("/emps")
public class EmpController {
    @Autowired
    EmpService empService;

//    @GetMapping
//    public Result page(@RequestParam(defaultValue = "1") Integer page,
//                       @RequestParam(defaultValue = "10") Integer pageSize,
//                       String name, Integer gender,
//                       @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
//                       @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end){
//        log.info("分页查询:{}, {}, {}, {}, {}, {}", page, pageSize, name, gender, begin, end);
//        PageResult<Emp> pageResult = empService.page(page, pageSize, name, gender, begin, end);
//        return Result.success(pageResult);
//    }
    @GetMapping
    public Result page(EmpPageQueryDTO empPageQueryDTO){
        log.info("分页查询:{}", empPageQueryDTO);
        PageResult<Emp> pageResult = empService.page(empPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 查询所有员工（下拉列表用）
     */
    @GetMapping("/list")
    public Result<List<Emp>> findAll(){
        log.info("查询所有员工");
        return Result.success(empService.findAll());
    }

    @LogOperation
    @PostMapping
    public Result<Void> save(@RequestBody Emp emp){
        log.info("新增加的员工：{}", emp);
        empService.save(emp);
        return Result.success();
    }

    @LogOperation
    @DeleteMapping
    public Result delete(@RequestParam List<Integer> ids){
        log.info("批量删除的员工: {}" , ids.toString());
        empService.delete(ids);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result getInfo(@PathVariable("id") Integer id){
        log.info("查询回显的员工iD: {}", id);
        Emp emp = empService.getInfo(id);
        return Result.success(emp);
    }

    @LogOperation
    @PutMapping
    public Result putInfo(@RequestBody Emp emp){
        log.info("修改的员工：{}", emp.toString());
        empService.update(emp);
        return Result.success();
    }


}
