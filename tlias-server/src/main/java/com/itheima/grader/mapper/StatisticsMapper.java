package com.itheima.grader.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 学情统计。三个方法对应三条 SQL，都是 GROUP BY，写完不用改。
 */
@Mapper
public interface StatisticsMapper {

    /** 均分与份数 */
    Map<String, Object> summary(@Param("clazzId") Long clazzId);

    /** 分数分档：{bucket: "90以上", cnt: 3} */
    List<Map<String, Object>> distribution(@Param("clazzId") Long clazzId);

    /** 高频问题 Top N */
    List<Map<String, Object>> topProblems(@Param("clazzId") Long clazzId,
                                          @Param("limit") int limit);

    /** 班级在册人数 */
    Integer countStudents(@Param("clazzId") Long clazzId);
}
