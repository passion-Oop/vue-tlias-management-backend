package com.itheima.system.emp.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.itheima.common.enums.Role;
import com.itheima.system.emp.mapper.EmpExprMapper;
import com.itheima.system.emp.mapper.EmpMapper;
import com.itheima.system.emp.dto.EmpPageQueryDTO;
import com.itheima.system.emp.entity.Emp;
import com.itheima.system.emp.entity.EmpExpr;
import com.itheima.system.log.entity.EmpLog;
import com.itheima.system.auth.vo.LoginVO;
import com.itheima.common.result.PageResult;
import com.itheima.system.log.service.EmpLogService;
import com.itheima.system.emp.service.EmpService;
import com.itheima.common.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class EmpServiceImpl implements EmpService {
    @Autowired
    private EmpMapper empMapper;

    @Autowired
    private EmpExprMapper empExprMapper;

    @Autowired 
    private EmpLogService empLogService;
 

    /**
     * 原始分页查询操作
     * @param page 页码
     * @param pageSize 每页记录数
     * @return
     */

//    @Override
//    public PageResult<Emp> page(Integer page, Integer pageSize) {
//
//        Integer start = (page - 1) * pageSize;
//        List<Emp> list = empMapper.list(start, pageSize);
//        Long count = empMapper.count();
//
//        return new PageResult<>(count, list);
//    }


//    @Override
//    public PageResult<Emp> page(Integer page, Integer pageSize, String name, Integer gender, LocalDate begin, LocalDate end) {
//        //设置分页参数PageHelper
//        PageHelper.startPage(page, pageSize);
//
//        //执行查询
//        List<Emp> empList = empMapper.list(name, gender, begin, end);
//
//        Page<Emp> empPage = (Page<Emp>) empList;
//        //解析查询结果并封装
//        return new PageResult<>(empPage.getTotal() , empPage.getResult());
//    }
    /**
     * PageHelper分页查询
     * @param empPageQueryDTO 前端数据的封装对象
     *
     * @return PageResult
     * <br><br>注意事项：
     *      <li>1. SQL后面是不能加上分号
     *      <li>2. PageHelper仅仅对紧跟在其后的第一个查询语句进行分页处理
     */
    @Override
    public PageResult<Emp> page(EmpPageQueryDTO empPageQueryDTO) {
        //设置分页参数PageHelper
        PageHelper.startPage(empPageQueryDTO.getPage(), empPageQueryDTO.getPageSize());

        //执行查询
        Page<Emp> empPage = (Page<Emp>) empMapper.list(empPageQueryDTO);
        //解析查询结果并封装
        return new PageResult<>(empPage.getTotal() , empPage.getResult());
    }

    @Override
    public List<Emp> findAll() {
        return empMapper.findAll();
    }

    /**
     *
     * @param emp 员工基本信息
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void save(Emp emp) {
        try {
            emp.setCreateTime(LocalDateTime.now());
            emp.setUpdateTime(LocalDateTime.now());
            emp.setRole(Role.fromJob(emp.getJob()).toString());
            empMapper.insert(emp);

            List<EmpExpr> exprList = emp.getExprList();
            if (!exprList.isEmpty()){
                exprList.forEach(empExpr -> empExpr.setEmpId(emp.getId()));
                empExprMapper.insertBatch(exprList);

            }
        } finally {
            EmpLog emplog = new EmpLog(null, LocalDateTime.now(), "新增的员工:" + emp);
            empLogService.insertLog(emplog);
        }

    }

    @Override
    @Transactional(rollbackFor = {Exception.class})
    public void delete(List<Integer> ids) {
        empMapper.deleteByIds(ids);

        empExprMapper.deleteByEmpIds(ids);
    }

    @Override
    public Emp getInfo(Integer id) {
        return empMapper.getInfo(id);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(Emp emp) {
        emp.setUpdateTime(LocalDateTime.now());
        empMapper.updateById(emp);
        empExprMapper.deleteByEmpIds(Collections.singletonList(emp.getId()));
        List<EmpExpr> exprList = emp.getExprList();
        if (!CollectionUtils.isEmpty(exprList)){
            exprList.forEach(empExpr -> empExpr.setEmpId(emp.getId()));
            empExprMapper.insertBatch(exprList);
        }


    }

    @Override
    public LoginVO login(Emp emp) {
        Emp e = empMapper.selectByUsernameAndPassword(emp);
        if (e != null){
            log.info("用户登录信息：{}", e);
            Map<String, Object> map = new HashMap<>();

            map.put("id", e.getId());
            map.put("username", e.getUsername());
            map.put("role", e.getRole());
            String jwt = JwtUtil.generateToken(map);
            return new LoginVO(e.getId(), e.getUsername(), e.getName(), jwt, e.getRole());
        }
        return null;
    }


}
