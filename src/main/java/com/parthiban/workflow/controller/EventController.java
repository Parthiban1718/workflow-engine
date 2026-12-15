package com.parthiban.workflow.controller;

import com.parthiban.workflow.dto.EventRequest;
import com.parthiban.workflow.dto.ExecutionResponse;
import com.parthiban.workflow.service.EventService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    /** Event fire pannu: matching workflows run aagum, results return aagum */
    @PostMapping
    public List<ExecutionResponse> fire(@Valid @RequestBody EventRequest request) {
        return service.fireEvent(request);
    }
}
