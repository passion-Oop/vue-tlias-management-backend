package com.itheima.grader.parser;

import lombok.Data;

/**
 * 页眉/页脚。只要文本，不要格式——检查项只有"有没有、内容对不对"。
 */
@Data
public class HeaderFooterModel {

    private String headerText;
    private String footerText;

    /** 页脚里是否含页码域（PAGE） */
    private boolean hasPageNumber;

    public boolean headerBlank() {
        return headerText == null || headerText.isBlank();
    }
}
