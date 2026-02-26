package cn.har01d.crm.vo;

import cn.har01d.crm.entity.SlaPolicy;
import cn.har01d.crm.entity.Ticket;

import java.time.LocalDateTime;

public record SlaPolicyVO(
        Long id,
        String name,
        String description,
        int responseTimeHours,
        int resolutionTimeHours,
        Ticket.TicketPriority priority,
        boolean active,
        boolean escalationEnabled,
        int escalationAfterHours,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static SlaPolicyVO from(SlaPolicy s) {
        return new SlaPolicyVO(s.getId(), s.getName(), s.getDescription(),
                s.getResponseTimeHours(), s.getResolutionTimeHours(), s.getPriority(),
                s.isActive(), s.isEscalationEnabled(), s.getEscalationAfterHours(),
                s.getCreatedAt(), s.getUpdatedAt());
    }
}
