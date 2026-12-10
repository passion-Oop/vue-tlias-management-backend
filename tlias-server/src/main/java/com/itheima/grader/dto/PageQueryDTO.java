package com.itheima.grader.dto;

import lombok.Data;

/**
 * 分页查询入参。字段名与 tlias 的 EmpPageQueryDTO 保持一致，方便抄。
 */
@Data
public class PageQueryDTO {

    private Integer page = 1;

    private Integer size = 10;

    private Long assignmentId;

    /** 0/1/2/3，空表示全部 */
    private String status;

    /** 姓名或学号模糊查 */
    private String keyword;

    /** 数据范围：老师 id，由服务端按登录态填充，前端传值无效 */
    private Integer teacherId;
}
