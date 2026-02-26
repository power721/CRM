package cn.har01d.crm.dto;

import cn.har01d.crm.entity.Ticket;
import jakarta.validation.constraints.NotBlank;

public record SlaPolicyDTO(
        @NotBlank String name,
        String description,
        int responseTimeHours,
        int resolutionTimeHours,
        Ticket.TicketPriority priority,
        boolean active,
        boolean escalationEnabled,
        int escalationAfterHours
) {}
