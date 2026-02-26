package cn.har01d.crm.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "email_logs")
public class EmailLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String toAddress;
    private String subject;

    @Column(length = 5000)
    private String body;

    @Enumerated(EnumType.STRING)
    private EmailDirection direction = EmailDirection.OUTBOUND;

    @Enumerated(EnumType.STRING)
    private EmailStatus status = EmailStatus.SENT;

    private String relatedEntityType;
    private Long relatedEntityId;

    private String templateName;
    private String errorMessage;

    private LocalDateTime sentAt;
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); if (sentAt == null) sentAt = LocalDateTime.now(); }

    public enum EmailDirection { OUTBOUND, INBOUND }
    public enum EmailStatus { SENT, DELIVERED, FAILED, PENDING }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getToAddress() { return toAddress; }
    public void setToAddress(String toAddress) { this.toAddress = toAddress; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public EmailDirection getDirection() { return direction; }
    public void setDirection(EmailDirection direction) { this.direction = direction; }
    public EmailStatus getStatus() { return status; }
    public void setStatus(EmailStatus status) { this.status = status; }
    public String getRelatedEntityType() { return relatedEntityType; }
    public void setRelatedEntityType(String relatedEntityType) { this.relatedEntityType = relatedEntityType; }
    public Long getRelatedEntityId() { return relatedEntityId; }
    public void setRelatedEntityId(Long relatedEntityId) { this.relatedEntityId = relatedEntityId; }
    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
