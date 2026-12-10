package com.itheima.system.clazz.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClazzPageQueryDTO {

    private String name;
    private LocalDate begin;
    private LocalDate end;
    private Integer page;
    private Integer pageSize;

    /** 数据范围：老师 id，由服务端按登录态填充，前端传值无效 */
    private Integer teacherId;
}
