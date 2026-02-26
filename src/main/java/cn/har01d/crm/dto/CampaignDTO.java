package cn.har01d.crm.dto;

import cn.har01d.crm.entity.Campaign;
import cn.har01d.crm.entity.Lead;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CampaignDTO(
        @NotBlank String name,
        Campaign.CampaignType type,
        Campaign.CampaignStatus status,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal budget,
        BigDecimal actualCost,
        Long templateId,
        String smsContent,
        Long ownerId,
        Lead.LeadSource channel
) {}
