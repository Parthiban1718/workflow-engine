package com.parthiban.workflow.service;

import com.parthiban.workflow.dto.*;
import com.parthiban.workflow.entity.Workflow;
import com.parthiban.workflow.entity.WorkflowAction;
import com.parthiban.workflow.entity.WorkflowCondition;
import com.parthiban.workflow.exception.ResourceNotFoundException;
import com.parthiban.workflow.repository.WorkflowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;

@Service
public class WorkflowService {

    private final WorkflowRepository workflowRepository;

    public WorkflowService(WorkflowRepository workflowRepository) {
        this.workflowRepository = workflowRepository;
    }

    @Transactional
    public WorkflowResponse create(WorkflowRequest request) {
        Workflow workflow = new Workflow();
        workflow.setName(request.name());
        workflow.setTriggerEvent(request.triggerEvent().trim().toUpperCase());

        if (request.conditions() != null) {
            for (ConditionRequest c : request.conditions()) {
                WorkflowCondition condition = new WorkflowCondition();
                condition.setFieldName(c.field());
                condition.setOperator(c.operator());
                condition.setFieldValue(c.value());
                workflow.addCondition(condition);
            }
        }

        for (ActionRequest a : request.actions()) {
            WorkflowAction action = new WorkflowAction();
            action.setType(a.type());
            action.setConfig(a.config() == null ? new HashMap<>() : new HashMap<>(a.config()));
            workflow.addAction(action);
        }

        return toResponse(workflowRepository.save(workflow));
    }

    @Transactional(readOnly = true)
    public List<WorkflowResponse> getAll() {
        return workflowRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public WorkflowResponse getById(Long id) {
        return toResponse(find(id));
    }

    @Transactional
    public WorkflowResponse toggleActive(Long id) {
        Workflow workflow = find(id);
        workflow.setActive(!workflow.isActive());
        return toResponse(workflow);
    }

    @Transactional
    public void delete(Long id) {
        workflowRepository.delete(find(id));
    }

    private Workflow find(Long id) {
        return workflowRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow kedaikala. id=" + id));
    }

    private WorkflowResponse toResponse(Workflow w) {
        List<WorkflowResponse.ConditionView> conditions = w.getConditions().stream()
                .map(c -> new WorkflowResponse.ConditionView(c.getFieldName(), c.getOperator(), c.getFieldValue()))
                .toList();
        List<WorkflowResponse.ActionView> actions = w.getActions().stream()
                .map(a -> new WorkflowResponse.ActionView(a.getType(), new HashMap<>(a.getConfig())))
                .toList();
        return new WorkflowResponse(w.getId(), w.getName(), w.getTriggerEvent(), w.isActive(), conditions, actions);
    }
}
