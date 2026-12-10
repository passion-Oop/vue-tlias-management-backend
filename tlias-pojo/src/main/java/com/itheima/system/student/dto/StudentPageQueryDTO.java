package com.itheima.system.student.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentPageQueryDTO {
    private String name;
    private Integer degree;
    private Integer clazzId;
    private Integer page;
    private Integer pageSize;

    /** 数据范围：老师 id，由服务端按登录态填充，前端传值无效 */
    private Integer teacherId;
}
