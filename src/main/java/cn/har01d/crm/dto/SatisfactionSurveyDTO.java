package cn.har01d.crm.dto;

import cn.har01d.crm.entity.SatisfactionSurvey;

public record SatisfactionSurveyDTO(
        Long customerId,
        Long ticketId,
        int rating,
        String feedback,
        SatisfactionSurvey.SurveyChannel channel,
        boolean anonymous
) {}
