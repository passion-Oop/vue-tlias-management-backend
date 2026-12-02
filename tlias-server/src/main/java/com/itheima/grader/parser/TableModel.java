package com.itheima.grader.parser;

import lombok.Data;

import java.util.List;

/**
 * 一个表格在内存里的样子。
 */
@Data
public class TableModel {

    /** 第几个表（从 0 开始） */
    private int index;

    private int rowCount;
    private int columnCount;

    /** 二维文本，按 [行][列] 取 */
    private List<List<String>> cells;

    /** 上边框线宽（磅）。三线表要求 0.75 */
    private Double topBorderWidth;

    /** 下边框线宽（磅） */
    private Double bottomBorderWidth;

    /** 内部横线是否存在（三线表应为 false） */
    private boolean hasInnerHorizontalBorder;

    /** 表头文本（第一行拼接），用于判断是不是"表4.1 xxx"这类题注表 */
    public String headerText() {
        if (cells == null || cells.isEmpty()) {
            return "";
        }
        return String.join(" | ", cells.get(0));
    }

    public String location() {
        return "第 " + (index + 1) + " 个表格";
    }
}
