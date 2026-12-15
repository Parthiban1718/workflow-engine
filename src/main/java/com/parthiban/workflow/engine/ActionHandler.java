package com.parthiban.workflow.engine;

import com.parthiban.workflow.entity.ActionType;
import java.util.Map;

/**
 * STRATEGY pattern: ovvoru action type ku oru handler class.
 * Pudhu action venum na: indha interface implement panni @Component podu. Vera edhuvum maathanum.
 */
public interface ActionHandler {

    ActionType supports();

    void execute(Map<String, String> config, Map<String, Object> context) throws Exception;
}
