package com.itheima.grader.engine;

import com.itheima.grader.parser.DocumentModel;
import lombok.Getter;

import java.util.Map;

/**
 * 检查器的输入。把"文档"和"参数"一起传，检查器只管判。
 */
@Getter
public class RuleContext {

    private final DocumentModel doc;
    private final RuleDefinition definition;
    private final Map<String, Object> params;

    public RuleContext(DocumentModel doc, RuleDefinition definition) {
        this.doc = doc;
        this.definition = definition;
        this.params = definition.getParams() == null ? Map.of() : definition.getParams();
    }

    /** 取字符串参数 */
    public String str(String key, String def) {
        Object v = params.get(key);
        return v == null ? def : String.valueOf(v);
    }

    /** 取数字参数 */
    public double num(String key, double def) {
        Object v = params.get(key);
        if (v == null) {
            return def;
        }
        try {
            return Double.parseDouble(String.valueOf(v));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    /** 取整数参数 */
    public int integer(String key, int def) {
        return (int) num(key, def);
    }

    /** 取布尔参数 */
    public boolean bool(String key, boolean def) {
        Object v = params.get(key);
        return v == null ? def : Boolean.parseBoolean(String.valueOf(v));
    }
}
