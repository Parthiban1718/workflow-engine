package com.parthiban.workflow.controller;

import com.parthiban.workflow.dto.WorkflowRequest;
import com.parthiban.workflow.dto.WorkflowResponse;
import com.parthiban.workflow.service.WorkflowService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/workflows")
public class WorkflowController {

    private final WorkflowService service;

    public WorkflowController(WorkflowService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkflowResponse create(@Valid @RequestBody WorkflowRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<WorkflowResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public WorkflowResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PatchMapping("/{id}/toggle")
    public WorkflowResponse toggle(@PathVariable Long id) {
        return service.toggleActive(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
