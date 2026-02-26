package cn.har01d.crm.dto;

import cn.har01d.crm.entity.Ticket;
import jakarta.validation.constraints.NotBlank;

public record TicketDTO(
        @NotBlank String title,
        String description,
        Ticket.TicketType type,
        Ticket.TicketPriority priority,
        Long customerId,
        Long assigneeId,
        Long slaPolicyId,
        String resolution
) {}
