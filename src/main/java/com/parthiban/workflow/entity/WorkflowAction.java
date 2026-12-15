package com.parthiban.workflow.entity;

import jakarta.persistence.*;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "workflow_action")
public class WorkflowAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workflow_id")
    private Workflow workflow;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false)
    private ActionType type;

    // Action ku thevaiyana settings (to, subject, url, ...) key-value ah save aagum
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "action_config", joinColumns = @JoinColumn(name = "action_id"))
    @MapKeyColumn(name = "config_key")
    @Column(name = "config_value", length = 1000)
    private Map<String, String> config = new HashMap<>();

    public Long getId() { return id; }
    public Workflow getWorkflow() { return workflow; }
    public void setWorkflow(Workflow workflow) { this.workflow = workflow; }
    public ActionType getType() { return type; }
    public void setType(ActionType type) { this.type = type; }
    public Map<String, String> getConfig() { return config; }
    public void setConfig(Map<String, String> config) { this.config = config; }
}
