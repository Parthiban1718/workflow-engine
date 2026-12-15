package com.parthiban.workflow.service;

import com.parthiban.workflow.dto.EventRequest;
import com.parthiban.workflow.dto.ExecutionResponse;
import com.parthiban.workflow.engine.WorkflowEngine;
import com.parthiban.workflow.repository.ExecutionLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    private final WorkflowEngine engine;
    private final ExecutionLogRepository logRepository;

    public EventService(WorkflowEngine engine, ExecutionLogRepository logRepository) {
        this.engine = engine;
        this.logRepository = logRepository;
    }

    public List<ExecutionResponse> fireEvent(EventRequest request) {
        return engine.process(request.eventType(), request.payload())
                .stream().map(ExecutionResponse::from).toList();
    }

    public List<ExecutionResponse> getLogs(Long workflowId) {
        var logs = (workflowId == null)
                ? logRepository.findAllByOrderByExecutedAtDesc()
                : logRepository.findByWorkflowIdOrderByExecutedAtDesc(workflowId);
        return logs.stream().map(ExecutionResponse::from).toList();
    }
}
