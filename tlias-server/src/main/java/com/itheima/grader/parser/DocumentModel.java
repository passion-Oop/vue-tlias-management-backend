package com.itheima.grader.parser;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 整篇文档的结构化表示。解析层的唯一输出，规则层的唯一输入。
 *
 * <p>约定：不在这里放任何"判定"逻辑，只放数据与查询辅助方法。
 */
@Data
public class DocumentModel {

    private String fileName;

    /** 正文段落（不含表格内的段落） */
    private List<ParagraphModel> paragraphs = new ArrayList<>();

    private List<TableModel> tables = new ArrayList<>();

    private HeaderFooterModel headerFooter = new HeaderFooterModel();

    /** 图片数量（用于"图 4.1 是否配了说明"这类规则） */
    private int imageCount;

    /** 全文纯文本（做字数、关键词检查用） */
    private String fullText = "";

    /** 取所有大纲级别为 level 的段落（0=一级标题） */
    public List<ParagraphModel> headings(int level) {
        return paragraphs.stream()
                .filter(p -> p.getOutlineLevel() != null && p.getOutlineLevel() == level)
                .toList();
    }

    /** 按文本前缀找段落，如"参考文献" */
    public ParagraphModel findByPrefix(String prefix) {
        return paragraphs.stream()
                .filter(p -> p.getText() != null && p.getText().trim().startsWith(prefix))
                .findFirst()
                .orElse(null);
    }

    /** 正文总字数（不含空白） */
    public int wordCount() {
        return fullText == null ? 0 : fullText.replaceAll("\\s", "").length();
    }
}
