package cn.har01d.crm.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ContactDTO(
        @NotBlank String name,
        @Email String email,
        String phone,
        String position,
        Long customerId,
        String notes
) {}
