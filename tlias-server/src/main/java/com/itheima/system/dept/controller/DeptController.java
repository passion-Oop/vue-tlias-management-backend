package com.itheima.system.dept.controller;

import com.itheima.system.log.annotation.LogOperation;
import com.itheima.system.dept.entity.Dept;
import com.itheima.common.enums.Role;
import com.itheima.common.result.Result;
import com.itheima.common.security.RequireRole;
import com.itheima.system.dept.service.DeptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@Slf4j
@RequestMapping("/depts")
@RestController
public class DeptController {
    @Autowired
    DeptService deptService;

    //@RequestMapping(value = "/depts", method = RequestMethod.GET)
    @RequireRole({Role.ADMIN, Role.TEACHER, Role.VIEWER})
    @GetMapping
    public Result list(){
        log.info("查询全部部门用户数据");
        List<Dept> deptList = deptService.findAll();
        return Result.success(deptList);
    }

    /*
     * 方式一： 通过实现HttpServletRequest这个接口 传递字段名 获取到id属性值
     */
//    @DeleteMapping("/depts")
//    public Result delete(HttpServletRequest httpServletRequest){
//
//        String deptId = httpServletRequest.getParameter("id");
//        Integer id = Integer.parseInt(deptId);
//        System.out.println(id);
//        return Result.success();
//    }

        /**
     * @方式二 利用 @RequestParam,这个注解 对 id 这个属性进行赋值
     * @return Result
     */
    @RequireRole(Role.ADMIN)
    @LogOperation
    @DeleteMapping
    public Result delete(@RequestParam("id") Integer id){
        log.info("删除部门:{}", id);
        deptService.deleteById(id);
        return Result.success();
    }
    /**
     * 如果返回的字段名和属性值的名称保持一致 那么可以省略 @RequestParam
     * @param
     * @return
     */
//    @DeleteMapping("/depts")
//
//    public Result delete(Integer id){
//        System.out.println(id);
//        return Result.success();
//    }

    @RequireRole(Role.ADMIN)
    @LogOperation
    @PostMapping
    public Result add(@RequestBody Dept dept){
        log.info("添加部门:{}", dept.toString());
        deptService.add(dept);
        return Result.success();
    }

    @RequireRole({Role.ADMIN, Role.TEACHER, Role.VIEWER})
    @GetMapping("/{id}")
    public Result getById(@PathVariable("id") Integer id){
        log.info("根据ID查询部门{}", id);
        Dept deptServiceById = deptService.getById(id);
        return Result.success(deptServiceById);
    }

    @RequireRole(Role.ADMIN)
    @LogOperation
    @PutMapping
    public Result update(@RequestBody Dept dept){
        log.info("更新部门:{}", dept);
        // deptService.update(dept);
        return Result.success();
    }


}
