package com.parthiban.workflow.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record WorkflowRequest(
        @NotBlank String name,
        @NotBlank String triggerEvent,
        @Valid List<ConditionRequest> conditions,
        @NotEmpty @Valid List<ActionRequest> actions) {
}
