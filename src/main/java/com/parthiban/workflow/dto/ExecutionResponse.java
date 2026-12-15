package com.parthiban.workflow.dto;

import com.parthiban.workflow.entity.ExecutionLog;
import java.time.LocalDateTime;

public record ExecutionResponse(
        Long id,
        Long workflowId,
        String workflowName,
        String status,
        String message,
        LocalDateTime executedAt) {

    public static ExecutionResponse from(ExecutionLog log) {
        return new ExecutionResponse(log.getId(), log.getWorkflowId(), log.getWorkflowName(),
                log.getStatus().name(), log.getMessage(), log.getExecutedAt());
    }
}
