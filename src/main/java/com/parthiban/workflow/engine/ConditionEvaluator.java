package com.parthiban.workflow.engine;

import com.parthiban.workflow.entity.WorkflowCondition;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Oru condition ah event payload kooda compare panni true/false solludhu.
 */
@Component
public class ConditionEvaluator {

    public boolean evaluate(WorkflowCondition condition, Map<String, Object> payload) {
        Object actualObj = payload.get(condition.getFieldName());
        String expected = condition.getFieldValue();

        if (actualObj == null) {
            // field illa na: NOT_EQUALS mattum true, mathadhu ellam false
            return condition.getOperator() == com.parthiban.workflow.entity.OperatorType.NOT_EQUALS;
        }
        String actual = String.valueOf(actualObj);

        return switch (condition.getOperator()) {
            case EQUALS -> actual.equalsIgnoreCase(expected);
            case NOT_EQUALS -> !actual.equalsIgnoreCase(expected);
            case CONTAINS -> actual.toLowerCase().contains(expected.toLowerCase());
            case GREATER_THAN -> compareNumbers(actual, expected) > 0;
            case LESS_THAN -> compareNumbers(actual, expected) < 0;
        };
    }

    private int compareNumbers(String actual, String expected) {
        try {
            return new BigDecimal(actual).compareTo(new BigDecimal(expected));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "GREATER_THAN / LESS_THAN ku number venum. actual=" + actual + ", expected=" + expected);
        }
    }
}
