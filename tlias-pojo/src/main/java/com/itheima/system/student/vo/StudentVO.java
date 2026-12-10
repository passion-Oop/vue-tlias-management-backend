package com.itheima.system.student.vo;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class StudentVO {

    private Integer id;
    private String name;
    private String no;
    private Integer gender;
    private String phone;
    private Integer degree;
    private String clazzName;
    private Short violationCount = 0; //违纪次数
    private Short violationScore = 0; //违纪扣分
    private LocalDateTime updateTime; //修改时间

}
