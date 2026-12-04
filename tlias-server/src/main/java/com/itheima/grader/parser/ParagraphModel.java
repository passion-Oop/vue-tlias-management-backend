package com.itheima.grader.parser;

import lombok.Data;

/**
 * 一个段落在内存里的样子。规则引擎只认它，不认 XWPFParagraph。
 *
 * <p>这样做的价值：解析层可以单独测试，规则层不用碰 POI。
 */
@Data
public class ParagraphModel {

    /** 在文档中的序号（从 0 开始）。报错时告诉学生"第 {index+1} 段" */
    private int index;

    /** 纯文本 */
    private String text;

    /** 段落样式 id，如 "1" / "2" / "a3"；Normal 为 null */
    private String styleId;

    /** 样式名，如 "heading 1" / "Normal" */
    private String styleName;

    /** 字号（磅）。null 表示没设直接格式，需要回退到样式定义 */
    private Double fontSize;

    /** 字体名（东亚字体优先） */
    private String fontName;

    /** 是否加粗 */
    private Boolean bold;

    /** 对齐：left / center / right / both */
    private String align;

    /** 首行缩进（twips，1 磅 = 20 twips） */
    private Integer firstLineIndentTwips;

    /** 首行缩进折算成"字符数"：twips / (字号 * 20) */
    private Double firstLineIndentChars;

    /** 悬挂缩进折算成"字符数"（参考文献用）；null = 没设或读不到 */
    private Double hangingIndentChars;

    /** 行距倍数（1.0 / 1.25 / 1.5）；固定值行距为 null */
    private Double lineSpacing;

    /** 大纲级别：0=一级标题，1=二级，2=三级，null=正文 */
    private Integer outlineLevel;
    /** 段落属性里勾了"段前分页" */
    private Boolean pageBreakBefore;

    /** 是否为空行 */
    public boolean isBlank() {
        return text == null || text.isBlank();
    }

    /** 给前端/日志用的位置描述 */
    public String location() {
        return "第 " + (index + 1) + " 段";
    }
}
