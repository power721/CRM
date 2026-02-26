package cn.har01d.crm.dto;

import cn.har01d.crm.entity.Deal;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DealDTO(
        @NotBlank String title,
        BigDecimal amount,
        Deal.DealStage stage,
        Long customerId,
        LocalDate expectedCloseDate,
        Integer probability,
        String description
) {}
