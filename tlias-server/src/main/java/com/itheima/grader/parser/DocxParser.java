package com.itheima.grader.parser;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.*;
import org.jspecify.annotations.NonNull;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTBorder;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTOnOff;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTRPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSpacing;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTStyle;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblBorders;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTcBorders;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STLineSpacingRule;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
                ParagraphModel pm = toModel(p, idx++, xw);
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
            HeaderFooterModel hf = createHf(xw);
            doc.setHeaderFooter(hf);

            // ④ 图片数量
            doc.setImageCount(xw.getAllPictures().size());
            doc.setFullText(all.toString());
        }
        return doc;
    }

    private static @NonNull HeaderFooterModel createHf(XWPFDocument xw) {
        HeaderFooterModel hf = new HeaderFooterModel();
        List<XWPFHeader> headers = xw.getHeaderList();
        if (!headers.isEmpty()) {
            hf.setHeaderText(headers.getFirst().getText());
        }
        List<XWPFFooter> footers = xw.getFooterList();
        if (!footers.isEmpty()) {
            String ft = footers.getFirst().getText();
            hf.setFooterText(ft);
            hf.setHasPageNumber(ft != null && ft.matches(".*\\d+.*"));
        }
        return hf;
    }

    /**
     * 读 run 的中文字体（rPr/rFonts@eastAsia）。
     *
     * <p>为什么不用 r.getFontFamily()：它读的是 rFonts@ascii，
     * 中文 Word 文档里这个值一般是 "Times New Roman"，
     * 真正的中文字体写在 eastAsia 里，读错就会把"黑体标题"判成"用了 Times New Roman"。
     *
     * <p>项目改用完整 ooxml schema（poi-ooxml-full），CTRPr/CTFonts 可用，
     * 不用再手动遍历 DOM。
     */
    private String readEastAsiaFont(XWPFRun run) {
        // 完整 schema 里 rFonts 定义是可重复元素，只有数组访问器（getRFontsArray）
        return eastAsiaOf(run.getCTR().getRPr());
    }

    /** 段落 → Model。核心是字号与缩进的兜底逻辑 */
    private ParagraphModel toModel(XWPFParagraph p, int index, XWPFDocument xw) {
        ParagraphModel paragraphModel = new ParagraphModel();
        paragraphModel.setIndex(index);
        paragraphModel.setText(p.getText());
        String styleId = p.getStyle();
        paragraphModel.setStyleId(styleId);

        paragraphModel.setStyleName(styleNameOf(xw, styleId));

        // 第一层：run 上的直接格式（学生手动改的）
        Double fontSize = null;
        String fontName = null;
        Boolean bold = null;
        if (!p.getRuns().isEmpty()) {
            XWPFRun r = p.getRuns().getFirst();
            fontSize = r.getFontSizeAsDouble();
            // 中文字体在 eastAsia 里，rFonts@ascii 通常是 Times New Roman，
            // 只读 ASCII 会把"黑体标题"全判成"用了 Times New Roman"
            String eastAsia = readEastAsiaFont(r);
            fontName = (eastAsia != null && !eastAsia.isBlank())
                    ? eastAsia : r.getFontFamily();
            bold = readBold(r);     // null = 没写，不能当"不加粗"
        }

        // 第二层：样式链（当前样式 → basedOn → …），第三层：文档默认
        // 只有 run 上没写的属性才往下找，写了的以直接格式为准
        if (fontSize == null || fontName == null || bold == null) {
            try {
                for (CTRPr rPr : styleRprChain(xw, styleId)) {
                    if (fontSize == null) fontSize = fontSizeOf(rPr);
                    if (fontName == null) fontName = eastAsiaOf(rPr);
                    if (bold == null) bold = boldOf(rPr);
                    if (fontSize != null && fontName != null && bold != null) break;
                }
                if (fontSize == null) {
                    // 链上都没有，最后看 docDefaults
                    XWPFStyles styles = xw.getStyles();
                    XWPFDefaultRunStyle def = styles == null ? null : styles.getDefaultRunStyle();
                    if (def != null && def.getFontSizeAsDouble() != null) {
                        fontSize = def.getFontSizeAsDouble();
                    }
                }
            } catch (Exception e) {
                // 样式读不到就当没查到：宁可少判一条，也不能让整份报告评分失败
                log.debug("样式兜底失败，第 {} 段保持 null: {}", index + 1, e.toString());
            }
        }

        paragraphModel.setFontSize(fontSize);
        paragraphModel.setFontName(fontName);
        paragraphModel.setBold(bold);

        // 对齐：POI 的 STJc 是 1=LEFT 2=CENTER 3=RIGHT 4=BOTH，
        // 早期版本写成 1=center 会整体错位一格（居中会被读成 right）
        if (p.getAlignment() != null) {
            switch (p.getAlignment().getValue()) {
                case 2 -> paragraphModel.setAlign("center");
                case 3 -> paragraphModel.setAlign("right");
                case 4 -> paragraphModel.setAlign("both");
                default -> paragraphModel.setAlign("left");
            }
        }

        // 段前分页（一级标题"另起一页"就是看这个）
        paragraphModel.setPageBreakBefore(p.isPageBreak());

        // 首行缩进：twips → 字符
        int fli = p.getFirstLineIndent();
        paragraphModel.setFirstLineIndentTwips(fli);
        if (fli != 0 && fontSize != null && fontSize > 0) {
            paragraphModel.setFirstLineIndentChars(UnitConverter.twipsToChars(fli, fontSize));
        }

        // 行距：只有 AUTO（单倍/多倍）才按倍数存；固定值/最小值存 null
        // getSpacingBetween() 在 AUTO 时返回倍数，在固定值/最小值时返回的是“磅”，
        // 不区分就会把“固定值 18 磅”读成“18 倍”
        try {
            CTPPr linePPr = p.getCTP().getPPr();
            CTSpacing spacing = (linePPr == null) ? null : linePPr.getSpacing();
            STLineSpacingRule.Enum lineRule = (spacing == null) ? null : spacing.getLineRule();
            if (lineRule == null || lineRule == STLineSpacingRule.AUTO) {
                double multiple = p.getSpacingBetween();
                if (multiple > 0) {
                    paragraphModel.setLineSpacing(multiple);
                }
            }
        } catch (Exception ignore) {
            // 读不到就不给行距，规则层按“未设置”处理
        }

        // 大纲级别：从 pPr 里读 outlineLvl
        try {
            CTPPr pPr = p.getCTP().getPPr();
            if (pPr != null && pPr.getOutlineLvl() != null) {
                paragraphModel.setOutlineLevel(pPr.getOutlineLvl().getVal().intValue());
            }
        } catch (Exception ignore) {
            // 读不到就当正文
        }
        return paragraphModel;
    }

    /**
     * 样式链：当前样式 → basedOn 父样式 → ……，按优先级从近到远。
     *
     * <p>为什么返回整条链：字号、字体、加粗可能分布在不同层，
     * 比如"标题 2"只定义了字号，字体其实继承自 Normal。
     */
    private List<CTRPr> styleRprChain(XWPFDocument xw, String styleId) {
        List<CTRPr> chain = new ArrayList<>(4);
        XWPFStyles styles = xw.getStyles();
        if (styles == null || styleId == null || styleId.isBlank()) {
            return chain;
        }
        // 正常文档不会成环，但坏文件可能互相 basedOn，visited 防死循环
        Set<String> visited = new HashSet<>();
        String id = styleId;
        while (id != null && !id.isBlank() && chain.size() < 10 && visited.add(id)) {
            XWPFStyle style = styles.getStyle(id);
            if (style == null) {
                break;      // 样式被删了，但段落还引用着
            }
            CTStyle ctStyle = style.getCTStyle();
            if (ctStyle != null && ctStyle.getRPr() != null) {
                chain.add(ctStyle.getRPr());
            }
            id = style.getBasisStyleID();
        }
        return chain;
    }

    /** rPr 上的字号：sz 单位半磅，÷2 得磅；没写返回 null */
    private static Double fontSizeOf(CTRPr rPr) {
        if (rPr == null || rPr.sizeOfSzArray() == 0) {
            return null;
        }
        Integer halfPt = toInt(rPr.getSzArray(0).getVal());
        return halfPt == null ? null : halfPt / 2.0;
    }

    /** rPr 上的中文字体：只认 eastAsia，读不到返回 null（不拿 ASCII 冒充中文） */
    private static String eastAsiaOf(CTRPr rPr) {
        if (rPr == null || rPr.sizeOfRFontsArray() == 0) {
            return null;
        }
        String eastAsia = rPr.getRFontsArray(0).getEastAsia();
        return (eastAsia == null || eastAsia.isBlank()) ? null : eastAsia;
    }

    /** rPr 上的加粗三态：null = 没写（继续往下找），true/false = 显式设置 */
    private static Boolean boldOf(CTRPr rPr) {
        if (rPr == null || rPr.sizeOfBArray() == 0) {
            return null;
        }
        CTOnOff b = rPr.getBArray(0);
        if (!b.isSetVal()) {
            return Boolean.TRUE;        // <w:b/> 本身就是"加粗"
        }
        String val = String.valueOf(b.getVal());
        return !("false".equalsIgnoreCase(val) || "0".equals(val) || "off".equalsIgnoreCase(val));
    }

    /** run 上的加粗三态：isBold() 分不清"没写"和"不加粗"，只能自己看有没有 b 元素 */
    private static Boolean readBold(XWPFRun run) {
        return boldOf(run.getCTR().getRPr());
    }

    /** XML 数值可能是 BigInteger / String，统一转 int；转不了返回 null */
    private static Integer toInt(Object v) {
        if (v == null) {
            return null;
        }
        try {
            return Integer.parseInt(v.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String styleNameOf(XWPFDocument xw, String styleId) {
        if (styleId == null || styleId.isBlank() || xw.getStyles() == null) {
            return null;
        }
        XWPFStyle style = xw.getStyles().getStyle(styleId);

        if (style != null) {
            return style.getName();
        }

        return null;
    }

    /** 表格 → Model */
    private TableModel toTable(XWPFTable xwpfTable, int index) {
        TableModel tableModel = new TableModel();
        tableModel.setIndex(index);
        tableModel.setRowCount(xwpfTable.getNumberOfRows());

        List<List<String>> cells = new ArrayList<>();
        for (XWPFTableRow row : xwpfTable.getRows()) {
            List<String> line = new ArrayList<>();
            for (XWPFTableCell c : row.getTableCells()) {
                line.add(c.getText() == null ? "" : c.getText().trim());
            }
            cells.add(line);
        }
        tableModel.setCells(cells);
        tableModel.setColumnCount(cells.isEmpty() ? 0 : cells.getFirst().size());

        // 读 tblBorders 判断是不是三线表
        //   sz 单位是 1/8 磅：0.75 磅 → 6，1.5 磅 → 12
        CTTblPr tblPr = xwpfTable.getCTTbl() == null ? null : xwpfTable.getCTTbl().getTblPr();
        CTTblBorders tblBorders = tblPr == null ? null : tblPr.getTblBorders();

        int topSz = borderSz(tblBorders == null ? null : tblBorders.getTop());
        tableModel.setTopBorderWidth(topSz / 8.0);          // 6 → 0.75 磅

        int bottomSz = borderSz(tblBorders == null ? null : tblBorders.getBottom());
        tableModel.setBottomBorderWidth(bottomSz / 8.0);

        // 内部横线：三线表除"表头下那一条"外，行与行之间不能再有线
        tableModel.setHasInnerHorizontalBorder(hasInnerHorizontalBorder(xwpfTable, tblBorders));

        return tableModel;
    }

    /**
     * 表格内部是否还有横向框线。
     *
     * <p>第 0 行下面那条是表头线（三线表的第三条线），不算内部横线；
     * 从第 1 行和它下一行之间的线开始算。
     */
    private boolean hasInnerHorizontalBorder(XWPFTable table, CTTblBorders tblBorders) {
        List<XWPFTableRow> rows = table.getRows();
        if (rows.size() <= 2) {
            return false;   // 只有表头 + 表尾，最多就是三线表那三条线
        }
        // 表级 insideH整表统一的内部横线宽度，单元格没单独设置时以它为准
        int insideH = borderSz(tblBorders == null ? null : tblBorders.getInsideH());

        for (int i = 1; i <= rows.size() - 2; i++) {
            List<XWPFTableCell> upperCells = rows.get(i).getTableCells();
            List<XWPFTableCell> lowerCells = rows.get(i + 1).getTableCells();
            int cols = Math.max(upperCells.size(), lowerCells.size());
            for (int c = 0; c < cols; c++) {
                // 同一条线两个单元格都能描述：上一行的下框线、下一行的上框线
                Integer upperBottom = c < upperCells.size() ? cellBorderSz(upperCells.get(c), false) : null;
                Integer lowerTop = c < lowerCells.size() ? cellBorderSz(lowerCells.get(c), true) : null;

                int lineSz;
                if ((upperBottom != null && upperBottom > 0) || (lowerTop != null && lowerTop > 0)) {
                    // 任意一边显式画了线就算有线（取较粗的一条）
                    lineSz = Math.max(upperBottom == null ? 0 : upperBottom, lowerTop == null ? 0 : lowerTop);
                } else if (upperBottom != null || lowerTop != null) {
                    lineSz = 0;     // 至少有一边显式 val="nil"，这条线被关掉了
                } else {
                    lineSz = insideH;   // 两边都没写，继承表格级设置
                }
                if (lineSz > 0) {
                    return true;
                }
            }
        }
        // 兜底：文档什么都没写、但样式是 Table Grid 时，Word 渲染会补上全部框线
        return isGridStyle(table);
    }

    /** 单元格某条边的线宽；null = 没写（继承表格样式），0 = 显式无线，>0 = 有线（1/8 磅） */
    private static Integer cellBorderSz(XWPFTableCell cell, boolean top) {
        if (cell.getCTTc() == null || cell.getCTTc().getTcPr() == null) {
            return null;
        }
        CTTcBorders borders = cell.getCTTc().getTcPr().getTcBorders();
        if (borders == null) {
            return null;
        }
        CTBorder border = top ? borders.getTop() : borders.getBottom();
        if (border == null) {
            return null;
        }
        return borderSz(border);
    }
    /** 一条边线的宽度（sz，1/8 磅）；没写或 val="nil" 一律当 0 */
    private static int borderSz(CTBorder border) {
        if (border == null) {
            return 0;
        }
        // val="nil" 表示显式"不要这条线"，此时 sz 往往是残留值，不能当有线
        if (border.getVal() != null && "nil".equalsIgnoreCase(border.getVal().toString())) {
            return 0;
        }
        // 写了边线但没写 sz：Word 默认 0.5 磅
        return border.getSz() == null ? 4 : border.getSz().intValue();
    }

    /** 表格样式是 Table Grid 时，Word 渲染会给所有单元格补上框线（文档里可能一条 borders 都没写） */
    private static boolean isGridStyle(XWPFTable table) {
        String styleId = table.getStyleID();
        return styleId != null && styleId.replace(" ", "").equalsIgnoreCase("TableGrid");
    }
}
