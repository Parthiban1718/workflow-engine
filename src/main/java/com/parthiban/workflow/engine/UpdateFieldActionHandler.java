package com.parthiban.workflow.engine;

import com.parthiban.workflow.entity.ActionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Event context la oru field ah maathum. Adutha actions ku maathina value theriyum.
 * Example: config = {"field":"status","value":"ESCALATED"}
 */
@Component
public class UpdateFieldActionHandler implements ActionHandler {

    private static final Logger log = LoggerFactory.getLogger(UpdateFieldActionHandler.class);

    @Override
    public ActionType supports() {
        return ActionType.UPDATE_FIELD;
    }

    @Override
    public void execute(Map<String, String> config, Map<String, Object> context) {
        String field = config.get("field");
        if (field == null || field.isBlank()) {
            throw new IllegalArgumentException("UPDATE_FIELD ku config la 'field' venum");
        }
        String value = TemplateResolver.resolve(config.getOrDefault("value", ""), context);
        context.put(field, value);
        log.info("FIELD UPDATED -> {} = {}", field, value);
    }
}
