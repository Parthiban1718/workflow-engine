package com.parthiban.workflow.dto;

import com.parthiban.workflow.entity.OperatorType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ConditionRequest(
        @NotBlank String field,
        @NotNull OperatorType operator,
        @NotBlank String value) {
}
