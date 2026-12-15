package com.parthiban.workflow.dto;

import com.parthiban.workflow.entity.ActionType;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

public record ActionRequest(
        @NotNull ActionType type,
        Map<String, String> config) {
}
