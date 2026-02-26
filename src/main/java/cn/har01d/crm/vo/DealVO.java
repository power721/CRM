package cn.har01d.crm.vo;

import cn.har01d.crm.entity.Deal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record DealVO(
        Long id,
        String title,
        BigDecimal amount,
        Deal.DealStage stage,
        CustomerRef customer,
        LocalDate expectedCloseDate,
        Integer probability,
        BigDecimal weightedAmount,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record CustomerRef(Long id, String name) {}

    public static DealVO from(Deal d) {
        CustomerRef ref = d.getCustomer() != null
                ? new CustomerRef(d.getCustomer().getId(), d.getCustomer().getName()) : null;
        BigDecimal weighted = null;
        if (d.getAmount() != null && d.getProbability() != null) {
            weighted = d.getAmount().multiply(BigDecimal.valueOf(d.getProbability())).divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
        }
        return new DealVO(d.getId(), d.getTitle(), d.getAmount(), d.getStage(),
                ref, d.getExpectedCloseDate(), d.getProbability(), weighted,
                d.getDescription(), d.getCreatedAt(), d.getUpdatedAt());
    }
}
