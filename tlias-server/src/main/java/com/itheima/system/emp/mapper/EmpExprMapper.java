package com.itheima.system.emp.mapper;

import com.itheima.system.emp.entity.EmpExpr;
import org.apache.ibatis.annotations.Mapper;


import java.util.List;

@Mapper
public interface EmpExprMapper {
     void insertBatch(List<EmpExpr> exprList);

     void deleteByEmpIds(List<Integer> ids);
}
