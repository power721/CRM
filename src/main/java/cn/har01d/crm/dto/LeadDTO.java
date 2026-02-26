package cn.har01d.crm.dto;

import cn.har01d.crm.entity.Lead;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LeadDTO(
        @NotBlank String name,
        @Email String email,
        String phone,
        String company,
        String position,
        Lead.LeadSource source,
        Lead.LeadStatus status,
        Integer score,
        String description,
        Long ownerId
) {}
