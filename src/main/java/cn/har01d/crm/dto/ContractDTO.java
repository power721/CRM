package cn.har01d.crm.dto;

import cn.har01d.crm.entity.Contract;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ContractDTO(
        @NotBlank String title,
        Long customerId,
        Long dealId,
        BigDecimal amount,
        Contract.ContractStatus status,
        LocalDate startDate,
        LocalDate endDate,
        String terms,
        String description
) {}
