package cn.har01d.crm.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "workflow_templates")
public class WorkflowTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    private TriggerType triggerType = TriggerType.MANUAL;

    @Enumerated(EnumType.STRING)
    private EntityScope entityScope = EntityScope.DEAL;

    @Column(length = 3000)
    private String triggerCondition; // JSON: { "field": "stage", "operator": "equals", "value": "CLOSED_WON" }

    @Column(length = 5000)
    private String actions; // JSON array: [{"type":"SEND_EMAIL","config":{...}}, {"type":"UPDATE_FIELD","config":{...}}]

    private boolean enabled = true;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by")
    private User createdBy;

    private int executionCount;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }

    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }

    public enum TriggerType { MANUAL, ON_CREATE, ON_UPDATE, ON_STAGE_CHANGE, SCHEDULED, ON_FIELD_CHANGE }
    public enum EntityScope { DEAL, CUSTOMER, CONTACT, LEAD, CONTRACT, TICKET }
    public enum ActionType { SEND_EMAIL, SEND_SMS, UPDATE_FIELD, CREATE_ACTIVITY, ASSIGN_USER, SEND_NOTIFICATION, WEBHOOK, WAIT }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public TriggerType getTriggerType() { return triggerType; }
    public void setTriggerType(TriggerType triggerType) { this.triggerType = triggerType; }
    public EntityScope getEntityScope() { return entityScope; }
    public void setEntityScope(EntityScope entityScope) { this.entityScope = entityScope; }
    public String getTriggerCondition() { return triggerCondition; }
    public void setTriggerCondition(String triggerCondition) { this.triggerCondition = triggerCondition; }
    public String getActions() { return actions; }
    public void setActions(String actions) { this.actions = actions; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
    public int getExecutionCount() { return executionCount; }
    public void setExecutionCount(int executionCount) { this.executionCount = executionCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
