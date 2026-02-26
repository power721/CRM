package cn.har01d.crm.vo;

import cn.har01d.crm.entity.Lead;
import cn.har01d.crm.entity.MarketingForm;

import java.time.LocalDateTime;

public record MarketingFormVO(
        Long id,
        String name,
        String description,
        String fieldsJson,
        boolean active,
        String redirectUrl,
        Lead.LeadSource channel,
        int submissionCount,
        OwnerRef owner,
        CampaignRef campaign,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record OwnerRef(Long id, String displayName) {}
    public record CampaignRef(Long id, String name) {}

    public static MarketingFormVO from(MarketingForm f) {
        OwnerRef oRef = f.getOwner() != null
                ? new OwnerRef(f.getOwner().getId(), f.getOwner().getDisplayName()) : null;
        CampaignRef cRef = f.getCampaign() != null
                ? new CampaignRef(f.getCampaign().getId(), f.getCampaign().getName()) : null;
        return new MarketingFormVO(f.getId(), f.getName(), f.getDescription(),
                f.getFieldsJson(), f.isActive(), f.getRedirectUrl(), f.getChannel(),
                f.getSubmissionCount(), oRef, cRef,
                f.getCreatedAt(), f.getUpdatedAt());
    }
}
