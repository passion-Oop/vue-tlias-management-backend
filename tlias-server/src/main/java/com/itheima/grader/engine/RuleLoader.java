package com.itheima.grader.engine;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 启动时把 rules.yaml 读成 List&lt;RuleDefinition&gt;。
 *
 * <p>读失败不抛异常——规则加载不了，系统仍要能启动（只是评不出分），
 * 免得老师一进系统就看到 500。
 */
@Slf4j
@Component
public class RuleLoader {

    @Getter
    private final List<RuleDefinition> all = new ArrayList<>();

    @PostConstruct
    public void load() {
        try (InputStream in = new ClassPathResource("rules.yaml").getInputStream()) {
            Yaml yaml = new Yaml();
            Map<String, Object> root = yaml.load(in);
            Object list = root == null ? null : root.get("rules");
            if (!(list instanceof List<?> items)) {
                log.warn("rules.yaml 里没有 rules 列表");
                return;
            }
            for (Object o : items) {
                if (o instanceof Map<?, ?> m) {
                    all.add(toDefinition(m));
                }
            }
            log.info("规则加载完成，共 {} 条", all.size());
        } catch (Exception e) {
            log.error("rules.yaml 加载失败", e);
        }
    }

    @SuppressWarnings("unchecked")
    private RuleDefinition toDefinition(Map<?, ?> m) {
        RuleDefinition d = new RuleDefinition();
        d.setId(str(m.get("id")));
        d.setName(str(m.get("name")));
        d.setChecker(str(m.get("checker")));
        d.setLevel(parseLevel(str(m.get("level"))));
        d.setWeight(m.get("weight") == null ? 3 : Integer.parseInt(str(m.get("weight"))));
        d.setMessage(str(m.get("message")));
        d.setSuggestion(str(m.get("suggestion")));
        d.setBasis(str(m.get("basis")));
        Object p = m.get("params");
        if (p instanceof Map<?, ?> pm) {
            pm.forEach((k, v) -> d.getParams().put(String.valueOf(k), v));
        }
        return d;
    }

    private RuleLevel parseLevel(String s) {
        if (s == null) {
            return RuleLevel.ERROR;
        }
        return switch (s.trim().toUpperCase()) {
            case "WARN", "WARNING" -> RuleLevel.WARN;
            case "INFO" -> RuleLevel.INFO;
            default -> RuleLevel.ERROR;
        };
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
