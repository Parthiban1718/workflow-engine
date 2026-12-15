package com.parthiban.workflow.engine;

import java.util.Map;

/**
 * "Hi {{name}}, ticket {{title}} created" -> payload la irundhu values replace pannum.
 */
public final class TemplateResolver {

    private TemplateResolver() {}

    public static String resolve(String template, Map<String, Object> context) {
        if (template == null) return null;
        String result = template;
        for (Map.Entry<String, Object> e : context.entrySet()) {
            result = result.replace("{{" + e.getKey() + "}}", String.valueOf(e.getValue()));
        }
        return result;
    }
}
