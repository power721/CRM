package cn.har01d.crm.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "sla_policies")
public class SlaPolicy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @Column(length = 2000)
    private String description;

    private int responseTimeHours;
    private int resolutionTimeHours;

    @Enumerated(EnumType.STRING)
    private Ticket.TicketPriority priority = Ticket.TicketPriority.MEDIUM;

    private boolean active = true;
    private boolean escalationEnabled = false;
    private int escalationAfterHours;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }

    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getResponseTimeHours() { return responseTimeHours; }
    public void setResponseTimeHours(int responseTimeHours) { this.responseTimeHours = responseTimeHours; }
    public int getResolutionTimeHours() { return resolutionTimeHours; }
    public void setResolutionTimeHours(int resolutionTimeHours) { this.resolutionTimeHours = resolutionTimeHours; }
    public Ticket.TicketPriority getPriority() { return priority; }
    public void setPriority(Ticket.TicketPriority priority) { this.priority = priority; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isEscalationEnabled() { return escalationEnabled; }
    public void setEscalationEnabled(boolean escalationEnabled) { this.escalationEnabled = escalationEnabled; }
    public int getEscalationAfterHours() { return escalationAfterHours; }
    public void setEscalationAfterHours(int escalationAfterHours) { this.escalationAfterHours = escalationAfterHours; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
