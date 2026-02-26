package cn.har01d.crm.vo;

import cn.har01d.crm.entity.SmsMessage;

import java.time.LocalDateTime;

public record SmsMessageVO(
        Long id,
        String phoneNumber,
        String content,
        SmsMessage.SmsStatus status,
        CampaignRef campaign,
        CustomerRef customer,
        LeadRef lead,
        String errorMessage,
        LocalDateTime sentAt,
        LocalDateTime createdAt
) {
    public record CampaignRef(Long id, String name) {}
    public record CustomerRef(Long id, String name) {}
    public record LeadRef(Long id, String name) {}

    public static SmsMessageVO from(SmsMessage s) {
        CampaignRef cRef = s.getCampaign() != null
                ? new CampaignRef(s.getCampaign().getId(), s.getCampaign().getName()) : null;
        CustomerRef cuRef = s.getCustomer() != null
                ? new CustomerRef(s.getCustomer().getId(), s.getCustomer().getName()) : null;
        LeadRef lRef = s.getLead() != null
                ? new LeadRef(s.getLead().getId(), s.getLead().getName()) : null;
        return new SmsMessageVO(s.getId(), s.getPhoneNumber(), s.getContent(), s.getStatus(),
                cRef, cuRef, lRef, s.getErrorMessage(), s.getSentAt(), s.getCreatedAt());
    }
}
