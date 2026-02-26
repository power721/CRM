package cn.har01d.crm.vo;

import cn.har01d.crm.entity.SatisfactionSurvey;

import java.time.LocalDateTime;

public record SatisfactionSurveyVO(
        Long id,
        CustomerRef customer,
        TicketRef ticket,
        int rating,
        String feedback,
        SatisfactionSurvey.SurveyChannel channel,
        boolean anonymous,
        LocalDateTime createdAt
) {
    public record CustomerRef(Long id, String name) {}
    public record TicketRef(Long id, String title) {}

    public static SatisfactionSurveyVO from(SatisfactionSurvey s) {
        CustomerRef cRef = s.getCustomer() != null
                ? new CustomerRef(s.getCustomer().getId(), s.getCustomer().getName()) : null;
        TicketRef tRef = s.getTicket() != null
                ? new TicketRef(s.getTicket().getId(), s.getTicket().getTitle()) : null;
        return new SatisfactionSurveyVO(s.getId(), cRef, tRef, s.getRating(),
                s.getFeedback(), s.getChannel(), s.isAnonymous(), s.getCreatedAt());
    }
}
