package com.itheima.system.auth.controller;

import com.itheima.system.emp.entity.Emp;
import com.itheima.system.auth.vo.LoginVO;
import com.itheima.common.result.Result;
import com.itheima.system.emp.service.EmpService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RequestMapping("/login")
@RestController
public class LoginController {

    @Autowired
    private EmpService empService;

    @PostMapping
    public Result login(@RequestBody Emp emp){
        log.info("用户发起登录请求：{}", emp);
        LoginVO loginInfo = empService.login(emp);
        if (loginInfo != null)
            return Result.success(loginInfo);
        else
            return Result.error("用户名或者密码错误");
    }
}
