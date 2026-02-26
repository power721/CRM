package cn.har01d.crm.vo;

import cn.har01d.crm.entity.Campaign;
import cn.har01d.crm.entity.Lead;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CampaignVO(
        Long id,
        String name,
        Campaign.CampaignType type,
        Campaign.CampaignStatus status,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal budget,
        BigDecimal actualCost,
        int targetCount,
        int sentCount,
        int openCount,
        int clickCount,
        int convertCount,
        TemplateRef emailTemplate,
        String smsContent,
        OwnerRef owner,
        Lead.LeadSource channel,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record TemplateRef(Long id, String name) {}
    public record OwnerRef(Long id, String displayName) {}

    public static CampaignVO from(Campaign c) {
        TemplateRef tRef = c.getEmailTemplate() != null
                ? new TemplateRef(c.getEmailTemplate().getId(), c.getEmailTemplate().getName()) : null;
        OwnerRef oRef = c.getOwner() != null
                ? new OwnerRef(c.getOwner().getId(), c.getOwner().getDisplayName()) : null;
        return new CampaignVO(c.getId(), c.getName(), c.getType(), c.getStatus(),
                c.getDescription(), c.getStartDate(), c.getEndDate(),
                c.getBudget(), c.getActualCost(),
                c.getTargetCount(), c.getSentCount(), c.getOpenCount(),
                c.getClickCount(), c.getConvertCount(),
                tRef, c.getSmsContent(), oRef, c.getChannel(),
                c.getCreatedAt(), c.getUpdatedAt());
    }
}
