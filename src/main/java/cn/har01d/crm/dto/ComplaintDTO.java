package cn.har01d.crm.dto;

import cn.har01d.crm.entity.Complaint;
import jakarta.validation.constraints.NotBlank;

public record ComplaintDTO(
        @NotBlank String title,
        String description,
        Complaint.ComplaintSeverity severity,
        Long customerId,
        Long handlerId,
        Long ticketId,
        String rootCause,
        String resolution,
        String preventionMeasures
) {}
