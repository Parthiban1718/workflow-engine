package com.parthiban.workflow.repository;

import com.parthiban.workflow.entity.ExecutionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExecutionLogRepository extends JpaRepository<ExecutionLog, Long> {
    List<ExecutionLog> findAllByOrderByExecutedAtDesc();
    List<ExecutionLog> findByWorkflowIdOrderByExecutedAtDesc(Long workflowId);
}
