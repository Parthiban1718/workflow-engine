package com.parthiban.workflow.repository;

import com.parthiban.workflow.entity.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkflowRepository extends JpaRepository<Workflow, Long> {
    List<Workflow> findByTriggerEventAndActiveTrue(String triggerEvent);
}
