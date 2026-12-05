package com.itheima.system.log.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.itheima.system.log.mapper.OperateLogMapper;
import com.itheima.system.log.entity.OperateLog;
import com.itheima.common.result.PageResult;
import com.itheima.system.log.service.OperateLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperateLogServiceImpl implements OperateLogService {

    @Autowired
    private OperateLogMapper operateLogMapper;

    /**
     * PageHelper分页查询操作日志
     */
    @Override
    public PageResult<OperateLog> page(Integer page, Integer pageSize) {
        //设置分页参数PageHelper
        PageHelper.startPage(page, pageSize);

        //执行查询
        List<OperateLog> operateLogList = operateLogMapper.list();

        Page<OperateLog> operateLogPage = (Page<OperateLog>) operateLogList;

        operateLogPage.close();
        
        //解析查询结果并封装
        return new PageResult<>(operateLogPage.getTotal(), operateLogPage.getResult());
    }


}
