package com.itheima.grader.dto;

import lombok.Data;

/**
 * 问题清单筛选：按等级过滤。
 */
@Data
public class ScoreQueryDTO {

    private Long reportId;

    /** ERROR / WARN / INFO，空表示全部 */
    private String level;

    private Integer page = 1;

    private Integer size = 50;
}
