package cn.har01d.crm.vo;

import cn.har01d.crm.entity.Complaint;

import java.time.LocalDateTime;

public record ComplaintVO(
        Long id,
        String title,
        String description,
        Complaint.ComplaintSeverity severity,
        Complaint.ComplaintStatus status,
        CustomerRef customer,
        HandlerRef handler,
        TicketRef ticket,
        String rootCause,
        String resolution,
        String preventionMeasures,
        LocalDateTime resolvedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record CustomerRef(Long id, String name) {}
    public record HandlerRef(Long id, String displayName) {}
    public record TicketRef(Long id, String title) {}

    public static ComplaintVO from(Complaint c) {
        CustomerRef cRef = c.getCustomer() != null
                ? new CustomerRef(c.getCustomer().getId(), c.getCustomer().getName()) : null;
        HandlerRef hRef = c.getHandler() != null
                ? new HandlerRef(c.getHandler().getId(), c.getHandler().getDisplayName()) : null;
        TicketRef tRef = c.getTicket() != null
                ? new TicketRef(c.getTicket().getId(), c.getTicket().getTitle()) : null;
        return new ComplaintVO(c.getId(), c.getTitle(), c.getDescription(), c.getSeverity(),
                c.getStatus(), cRef, hRef, tRef, c.getRootCause(), c.getResolution(),
                c.getPreventionMeasures(), c.getResolvedAt(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
