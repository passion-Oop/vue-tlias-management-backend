package com.itheima.grader.parser;

/**
 * 单位换算。POI 里单位极乱（twips / EMU / 磅 / 半磅），这里是唯一的换算入口。
 *
 * <p><b>坑</b>：首行缩进 getFirstLineIndent() 返回 twips（1/20 磅），
 * 不是"字符数"。判断"是否缩进 2 字符"必须除以（字号 × 20），否则永远判错。
 */
public final class UnitConverter {

    private UnitConverter() {
    }

    /** twips → 磅 */
    public static double twipsToPt(int twips) {
        return twips / 20.0;
    }

    /** 磅 → twips */
    public static int ptToTwips(double pt) {
        return (int) Math.round(pt * 20);
    }

    /**
     * twips → 字符数。
     *
     * @param twips    首行缩进 twips
     * @param fontPt   正文字号（磅），如小四=12
     * @return 折算后的字符数，如 2.0 表示缩进 2 个字符
     */
    public static double twipsToChars(int twips, double fontPt) {
        if (fontPt <= 0) {
            return 0;
        }
        return twips / (fontPt * 20.0);
    }

    /** 中文字号名 → 磅值 */
    public static double cnSizeToPt(String cn) {
        if (cn == null) {
            return 0;
        }
        return switch (cn.trim()) {
            case "初号" -> 42;
            case "小初" -> 36;
            case "一号" -> 26;
            case "小一" -> 24;
            case "二号" -> 22;
            case "小二" -> 18;
            case "三号" -> 16;
            case "小三" -> 15;
            case "四号" -> 14;
            case "小四" -> 12;
            case "五号" -> 10.5;
            case "小五" -> 9;
            default -> 0;
        };
    }

    /** 行距：POI 的 SPACING_LINE_RULE 转成可读值 */
    public static Double lineRuleToMultiple(int rule, int between) {
        // rule: 0=AUTO(按倍) 1=EXACT 2=AT_LEAST
        if (rule == 0 && between > 0) {
            return between / 240.0;   // 240 twips = 单倍
        }
        return null;                  // 固定值/最小值不按倍数算
    }
}
