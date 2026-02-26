package cn.har01d.crm.dto;

import cn.har01d.crm.entity.Lead;
import jakarta.validation.constraints.NotBlank;

public record MarketingFormDTO(
        @NotBlank String name,
        String description,
        String fieldsJson,
        boolean active,
        String redirectUrl,
        Lead.LeadSource channel,
        Long ownerId,
        Long campaignId
) {}
