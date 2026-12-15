package com.parthiban.workflow.controller;

import com.parthiban.workflow.dto.ExecutionResponse;
import com.parthiban.workflow.jdbc.ExecutionSummaryDao;
import com.parthiban.workflow.service.EventService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/executions")
public class ExecutionController {

    private final EventService eventService;
    private final ExecutionSummaryDao summaryDao;

    public ExecutionController(EventService eventService, ExecutionSummaryDao summaryDao) {
        this.eventService = eventService;
        this.summaryDao = summaryDao;
    }

    @GetMapping
    public List<ExecutionResponse> getLogs(@RequestParam(required = false) Long workflowId) {
        return eventService.getLogs(workflowId);
    }

    /** Plain JDBC use panra report API */
    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return Map.of(
                "byStatus", summaryDao.countByStatus(),
                "byWorkflow", summaryDao.countByWorkflow());
    }
}
