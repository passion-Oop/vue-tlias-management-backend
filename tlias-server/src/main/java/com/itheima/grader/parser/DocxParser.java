package com.itheima.grader.parser;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPPr;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * docx 解析器：XWPFDocument → DocumentModel。
 *
 * <p><b>这是全项目的命门</b>。它能跑通，后面都是体力活；跑不通，后面全是坑。
 *
 * <p>三个必须处理的坑：
 * <ol>
 *   <li>字号可能返回 null（段落没设直接格式）→ 回退到段落样式</li>
 *   <li>首行缩进单位是 twips，要除以（字号×20）才是字符数</li>
 *   <li>表格里的段落不会被 getParagraphs() 返回，要单独处理</li>
 * </ol>
 */
@Slf4j
@Component
public class DocxParser {

    public DocumentModel parse(InputStream in) throws Exception {
        DocumentModel doc = new DocumentModel();
        try (XWPFDocument xw = new XWPFDocument(in)) {

            // ① 正文段落
            int idx = 0;
            StringBuilder all = new StringBuilder();
            for (XWPFParagraph p : xw.getParagraphs()) {
                ParagraphModel pm = toModel(p, idx++);
                doc.getParagraphs().add(pm);
                if (!pm.isBlank()) {
                    all.append(pm.getText()).append('\n');
                }
            }

            // ② 表格
            int ti = 0;
            for (XWPFTable t : xw.getTables()) {
                doc.getTables().add(toTable(t, ti++));
            }

            // ③ 页眉页脚（只取第一组）
            HeaderFooterModel hf = new HeaderFooterModel();
            List<XWPFHeader> headers = xw.getHeaderList();
            if (!headers.isEmpty()) {
                hf.setHeaderText(headers.get(0).getText());
            }
            List<XWPFFooter> footers = xw.getFooterList();
            if (!footers.isEmpty()) {
                String ft = footers.get(0).getText();
                hf.setFooterText(ft);
                hf.setHasPageNumber(ft != null && ft.matches(".*\\d+.*"));
            }
            doc.setHeaderFooter(hf);

            // ④ 图片数量
            doc.setImageCount(xw.getAllPictures().size());
            doc.setFullText(all.toString());
        }
        return doc;
    }

    /**
     * 读 run 的中文字体（rPr/rFonts@eastAsia）。
     *
     * <p>为什么不用 r.getFontFamily()：它读的是 rFonts@ascii，
     * 中文 Word 文档里这个值一般是 "Times New Roman"，
     * 真正的中文字体写在 eastAsia 里，读错就会把"黑体标题"判成"用了 Times New Roman"。
     */
    private String readEastAsiaFont(XWPFRun run) {
        org.w3c.dom.Node node = run.getCTR().getDomNode();
        org.w3c.dom.NodeList kids = node.getChildNodes();
        for (int i = 0; i < kids.getLength(); i++) {
            org.w3c.dom.Node kid = kids.item(i);
            if (!"rPr".equals(kid.getLocalName())) {
                continue;
            }
            org.w3c.dom.NodeList props = kid.getChildNodes();
            for (int j = 0; j < props.getLength(); j++) {
                org.w3c.dom.Node prop = props.item(j);
                if ("rFonts".equals(prop.getLocalName()) && prop.getAttributes() != null) {
                    org.w3c.dom.Node attr = prop.getAttributes().getNamedItem("eastAsia");
                    if (attr != null) {
                        return attr.getNodeValue();
                    }
                }
            }
        }
        return null;
    }

    /** 段落 → Model。核心是字号与缩进的兜底逻辑 */
    private ParagraphModel toModel(XWPFParagraph p, int index) {
        ParagraphModel m = new ParagraphModel();
        m.setIndex(index);
        m.setText(p.getText());
        m.setStyleId(p.getStyle());
        m.setStyleName(p.getStyleID());

        // 字号：先看第一个 run，拿不到就回退到默认
        Double fontSize = null;
        String fontName = null;
        Boolean bold = null;
        if (!p.getRuns().isEmpty()) {
            XWPFRun r = p.getRuns().get(0);
            if (r.getFontSizeAsDouble() != null) {
                fontSize = r.getFontSizeAsDouble();
            }
            // 中文字体在 eastAsia 里，rFonts@ascii 通常是 Times New Roman，
            // 只读 ascii 会把"黑体标题"全判成"用了 Times New Roman"
            // 走 DOM 读 rPr/rFonts@eastAsia：
            // poi-ooxml-lite 里 CTRPr 的 isSetRFonts() 被裁掉了，编译不过
            String eastAsia = readEastAsiaFont(r);
            fontName = (eastAsia != null && !eastAsia.isBlank())
                    ? eastAsia : r.getFontFamily();
            bold = r.isBold();
        }
        // TODO 贺拓境：fontSize == null 时，按 styleId 去 xw.getStyles() 查样式定义
        //   否则"标题是样式定义的、正文是直接格式的"这种文档会全判错
        m.setFontSize(fontSize);
        m.setFontName(fontName);
        m.setBold(bold);

        // 对齐：POI 的 STJc 是 1=LEFT 2=CENTER 3=RIGHT 4=BOTH，
        // 早期版本写成 1=center 会整体错位一格（居中会被读成 right）
        if (p.getAlignment() != null) {
            switch (p.getAlignment().getValue()) {
                case 2 -> m.setAlign("center");
                case 3 -> m.setAlign("right");
                case 4 -> m.setAlign("both");
                default -> m.setAlign("left");
            }
        }

        // 段前分页（一级标题"另起一页"就是看这个）
        m.setPageBreakBefore(p.isPageBreak());

        // 首行缩进：twips → 字符
        int fli = p.getFirstLineIndent();
        m.setFirstLineIndentTwips(fli);
        if (fli != 0 && fontSize != null && fontSize > 0) {
            m.setFirstLineIndentChars(UnitConverter.twipsToChars(fli, fontSize));
        }

        // 行距（POI 返回原始 double，0 表示未设置）
        double sp = p.getSpacingBetween();
        if (sp > 0) {
            m.setLineSpacing(sp >= 1 ? sp : sp * 12);   // 240 表示单倍
        }

        // 大纲级别：从 pPr 里读 outlineLvl
        try {
            CTPPr pPr = p.getCTP().getPPr();
            if (pPr != null && pPr.getOutlineLvl() != null) {
                m.setOutlineLevel(pPr.getOutlineLvl().getVal().intValue());
            }
        } catch (Exception ignore) {
            // 读不到就当正文
        }
        return m;
    }

    /** 表格 → Model */
    private TableModel toTable(XWPFTable t, int index) {
        TableModel m = new TableModel();
        m.setIndex(index);
        m.setRowCount(t.getNumberOfRows());

        List<List<String>> cells = new ArrayList<>();
        for (XWPFTableRow row : t.getRows()) {
            List<String> line = new ArrayList<>();
            for (XWPFTableCell c : row.getTableCells()) {
                line.add(c.getText() == null ? "" : c.getText().trim());
            }
            cells.add(line);
        }
        m.setCells(cells);
        m.setColumnCount(cells.isEmpty() ? 0 : cells.get(0).size());

        // TODO 贺拓境：读 tblBorders 判断是不是三线表
        //   t.getCTTbl().getTblPr().getTblBorders() → top/bottom sz（单位 1/8 磅）
        return m;
    }
}
