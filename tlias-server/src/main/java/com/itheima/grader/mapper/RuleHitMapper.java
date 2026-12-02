package com.itheima.grader.mapper;

import com.itheima.grader.entity.RuleHit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RuleHitMapper {

    /** 批量插入，一次 30 条以内，用 foreach 拼 values 就够 */
    void batchInsert(@Param("list") List<RuleHit> list);

    List<RuleHit> listByReportId(Long reportId);

    /** 重评前先清空旧结果 */
    void deleteByReportId(Long reportId);
}
