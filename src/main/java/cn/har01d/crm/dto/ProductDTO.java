package cn.har01d.crm.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record ProductDTO(
        @NotBlank String name,
        String description,
        BigDecimal price,
        String category,
        String sku,
        boolean active
) {}
