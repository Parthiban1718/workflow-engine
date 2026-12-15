package com.parthiban.workflow.engine;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.parthiban.workflow.entity.*;
import com.parthiban.workflow.repository.ExecutionLogRepository;
import com.parthiban.workflow.repository.WorkflowRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * HEART of the project.
 * Event vandha: matching active workflows edu -> conditions check -> actions run -> log save.
 */
@Service
public class WorkflowEngine {

    private static final Logger log = LoggerFactory.getLogger(WorkflowEngine.class);

    private final WorkflowRepository workflowRepository;
    private final ExecutionLogRepository logRepository;
    private final ConditionEvaluator conditionEvaluator;
    private final ActionHandlerFactory handlerFactory;
    private final ObjectMapper objectMapper;

    public WorkflowEngine(WorkflowRepository workflowRepository,
                          ExecutionLogRepository logRepository,
                          ConditionEvaluator conditionEvaluator,
                          ActionHandlerFactory handlerFactory,
                          ObjectMapper objectMapper) {
        this.workflowRepository = workflowRepository;
        this.logRepository = logRepository;
        this.conditionEvaluator = conditionEvaluator;
        this.handlerFactory = handlerFactory;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public List<ExecutionLog> process(String eventType, Map<String, Object> payload) {
        Map<String, Object> safePayload = (payload == null) ? new HashMap<>() : payload;

        List<Workflow> workflows =
                workflowRepository.findByTriggerEventAndActiveTrue(eventType.trim().toUpperCase());
        log.info("Event {} -> {} workflow(s) matched", eventType, workflows.size());

        List<ExecutionLog> results = new ArrayList<>();
        for (Workflow workflow : workflows) {
            results.add(runWorkflow(workflow, safePayload));
        }
        return results;
    }

    private ExecutionLog runWorkflow(Workflow workflow, Map<String, Object> payload) {
        // Ovvoru workflow ku thani copy: oru workflow maathina value vera workflow ah bathikaadhu
        Map<String, Object> context = new HashMap<>(payload);
        ExecutionLog executionLog = new ExecutionLog(workflow.getId(), workflow.getName(), toJson(payload));

        try {
            boolean allMatched = true;
            for (WorkflowCondition condition : workflow.getConditions()) {
                if (!conditionEvaluator.evaluate(condition, context)) {
                    allMatched = false;
                    break;
                }
            }

            if (!allMatched) {
                executionLog.setStatus(ExecutionStatus.SKIPPED);
                executionLog.setMessage("Conditions match aagala, actions run aagala");
            } else {
                int count = 0;
                for (WorkflowAction action : workflow.getActions()) {
                    ActionHandler handler = handlerFactory.getHandler(action.getType());
                    handler.execute(new HashMap<>(action.getConfig()), context);
                    count++;
                }
                executionLog.setStatus(ExecutionStatus.SUCCESS);
                executionLog.setMessage(count + " action(s) successful ah execute aachu");
            }
        } catch (Exception e) {
            log.error("Workflow {} fail aachu: {}", workflow.getName(), e.getMessage());
            executionLog.setStatus(ExecutionStatus.FAILED);
            executionLog.setMessage(e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        return logRepository.save(executionLog);
    }

    private String toJson(Map<String, Object> payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            return json.length() > 2000 ? json.substring(0, 2000) : json;
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
