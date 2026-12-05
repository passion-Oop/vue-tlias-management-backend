package com.itheima.system.log.aspect;

import com.itheima.system.log.annotation.LogOperation;
import com.itheima.system.emp.mapper.EmpMapper;
import com.itheima.system.log.mapper.OperateLogMapper;
import com.itheima.system.emp.entity.Emp;
import com.itheima.system.log.entity.OperateLog;
import com.itheima.common.context.BaseContext;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;

@Aspect
@Slf4j
@Component
public class OperationLogAspect {
    @Autowired
    private OperateLogMapper operateLogMapper;

    @Around("@annotation(com.itheima.system.log.annotation.LogOperation)")
    public Object logOperation(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {

        long startTime = System.currentTimeMillis();
        Object proceed = proceedingJoinPoint.proceed();
        long endTime = System.currentTimeMillis();



        OperateLog operateLog = new OperateLog();
        operateLog.setOperateEmpId(getCurrentUserId());
        operateLog.setOperateTime(LocalDateTime.now());
        operateLog.setClassName(proceedingJoinPoint.getTarget().getClass().getName());
        operateLog.setMethodName(proceedingJoinPoint.getSignature().getName());
        operateLog.setMethodParams(Arrays.toString(proceedingJoinPoint.getArgs()));
        operateLog.setReturnValue(proceed.toString());
        operateLog.setCostTime(endTime - startTime);

        //你把operate对象的属性值写到日志里面
        log.info(
                "operateLog: {}, operateEmpId: {}, operateTime: {}, className: {}, methodName: {}, methodParams: {}, returnValue: {}, costTime: {}",
                operateLog.getId(), operateLog.getOperateEmpId(), operateLog.getOperateTime(), operateLog.getClassName(),
                operateLog.getMethodName(), operateLog.getMethodParams(), operateLog.getReturnValue(), operateLog.getCostTime()
        );

        operateLogMapper.insert(operateLog);
        return proceed;
    }

    private Integer getCurrentUserId() {
        return BaseContext.getCurrentId();
    }
}
