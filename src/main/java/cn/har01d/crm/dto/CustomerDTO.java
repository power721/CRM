package cn.har01d.crm.dto;

import cn.har01d.crm.entity.Customer;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerDTO(
        @NotBlank String name,
        @Email String email,
        String phone,
        String company,
        Customer.CustomerStatus status,
        String industry,
        String address,
        String notes
) {}
