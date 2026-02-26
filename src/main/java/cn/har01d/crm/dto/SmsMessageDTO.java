package cn.har01d.crm.dto;

import java.util.List;

public record SmsMessageDTO(
        String content,
        List<String> phoneNumbers,
        Long campaignId,
        Long customerId,
        Long leadId
) {}
