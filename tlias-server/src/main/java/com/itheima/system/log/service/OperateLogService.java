package com.itheima.service;

import com.itheima.entity.OperateLog;
import com.itheima.result.PageResult;

public interface OperateLogService {

    public PageResult<OperateLog> page(Integer page, Integer pageSize);


}
