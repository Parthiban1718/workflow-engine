package com.parthiban.workflow.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "execution_log")
public class ExecutionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long workflowId;
    private String workflowName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExecutionStatus status;

    @Column(length = 1000)
    private String message;

    @Column(length = 2000)
    private String eventPayload;

    private LocalDateTime executedAt = LocalDateTime.now();

    public ExecutionLog() {}

    public ExecutionLog(Long workflowId, String workflowName, String eventPayload) {
        this.workflowId = workflowId;
        this.workflowName = workflowName;
        this.eventPayload = eventPayload;
    }

    public Long getId() { return id; }
    public Long getWorkflowId() { return workflowId; }
    public String getWorkflowName() { return workflowName; }
    public ExecutionStatus getStatus() { return status; }
    public void setStatus(ExecutionStatus status) { this.status = status; }
    public String getMessage() { return message; }
    public void setMessage(String message) {
        this.message = (message != null && message.length() > 1000) ? message.substring(0, 1000) : message;
    }
    public String getEventPayload() { return eventPayload; }
    public LocalDateTime getExecutedAt() { return executedAt; }
}
