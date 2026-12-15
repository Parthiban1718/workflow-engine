package com.parthiban.workflow.engine;

import com.parthiban.workflow.entity.ActionType;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * FACTORY pattern: ActionType kudutha, sariyaana handler ah tharum.
 * Spring ellaa ActionHandler beans ayum list ah inject pannum.
 */
@Component
public class ActionHandlerFactory {

    private final Map<ActionType, ActionHandler> handlers = new EnumMap<>(ActionType.class);

    public ActionHandlerFactory(List<ActionHandler> handlerList) {
        for (ActionHandler handler : handlerList) {
            handlers.put(handler.supports(), handler);
        }
    }

    public ActionHandler getHandler(ActionType type) {
        ActionHandler handler = handlers.get(type);
        if (handler == null) {
            throw new IllegalStateException("Indha action type ku handler illa: " + type);
        }
        return handler;
    }
}
