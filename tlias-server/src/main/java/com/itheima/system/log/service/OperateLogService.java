package com.itheima.system.log.service;

import com.itheima.system.log.entity.OperateLog;
import com.itheima.common.result.PageResult;

public interface OperateLogService {

    public PageResult<OperateLog> page(Integer page, Integer pageSize);


}
