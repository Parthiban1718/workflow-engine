package com.parthiban.workflow.dto;

import com.parthiban.workflow.entity.ActionType;
import com.parthiban.workflow.entity.OperatorType;
import java.util.List;
import java.util.Map;

public record WorkflowResponse(
        Long id,
        String name,
        String triggerEvent,
        boolean active,
        List<ConditionView> conditions,
        List<ActionView> actions) {

    public record ConditionView(String field, OperatorType operator, String value) {}

    public record ActionView(ActionType type, Map<String, String> config) {}
}
