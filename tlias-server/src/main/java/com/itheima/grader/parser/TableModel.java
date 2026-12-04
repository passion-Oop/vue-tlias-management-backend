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

    /**
     * 表格前面有多少个正文段落（不含表格内段落）。
     *
     * <p>同一份报告里既有封面信息表、又有正文数据表、还有成绩评定表，
     * 只按“第几个表”分不清谁该按三线表查，要靠它落在正文区间。
     */
    private int paragraphPosition;

    private int rowCount;
    private int columnCount;

    /** 二维文本，按 [行][列] 取 */
    private List<List<String>> cells;

    /** 上边框线宽（磅）。三线表要求 0.75；null = 文档没写，无法判定 */
    private Double topBorderWidth;

    /** 下边框线宽（磅）。null = 文档没写 */
    private Double bottomBorderWidth;

    /** 表头行与第一数据行之间的横线宽度（磅）。三线表要求 0.5；null = 无法判定 */
    private Double middleBorderWidth;

    /** 内部横线是否存在（三线表应为 false） */
    private boolean hasInnerHorizontalBorder;

    /** 表内字号（磅，取第一个有直接字号的非表头单元格）；null = 读不到，无法判定 */
    private Double cellFontSize;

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
