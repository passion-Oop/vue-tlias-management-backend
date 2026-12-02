package com.itheima.grader.service;

import com.itheima.grader.vo.RuleVO;

import java.util.List;

/**
 * 规则查询。规则真正的加载在 engine.RuleLoader，这里只是给接口层用的门面。
 */
public interface RuleService {

    List<RuleVO> listAll();
}
