package cn.har01d.crm.vo;

import cn.har01d.crm.entity.Ticket;

import java.time.LocalDateTime;

public record TicketVO(
        Long id,
        String title,
        String description,
        Ticket.TicketType type,
        Ticket.TicketPriority priority,
        Ticket.TicketStatus status,
        CustomerRef customer,
        AssigneeRef assignee,
        SlaRef slaPolicy,
        String resolution,
        LocalDateTime dueDate,
        LocalDateTime resolvedAt,
        LocalDateTime closedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record CustomerRef(Long id, String name) {}
    public record AssigneeRef(Long id, String displayName) {}
    public record SlaRef(Long id, String name) {}

    public static TicketVO from(Ticket t) {
        CustomerRef cRef = t.getCustomer() != null
                ? new CustomerRef(t.getCustomer().getId(), t.getCustomer().getName()) : null;
        AssigneeRef aRef = t.getAssignee() != null
                ? new AssigneeRef(t.getAssignee().getId(), t.getAssignee().getDisplayName()) : null;
        SlaRef sRef = t.getSlaPolicy() != null
                ? new SlaRef(t.getSlaPolicy().getId(), t.getSlaPolicy().getName()) : null;
        return new TicketVO(t.getId(), t.getTitle(), t.getDescription(), t.getType(),
                t.getPriority(), t.getStatus(), cRef, aRef, sRef, t.getResolution(),
                t.getDueDate(), t.getResolvedAt(), t.getClosedAt(),
                t.getCreatedAt(), t.getUpdatedAt());
    }
}
