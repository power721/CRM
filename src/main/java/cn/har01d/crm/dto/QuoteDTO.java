package cn.har01d.crm.dto;

import cn.har01d.crm.entity.Quote;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record QuoteDTO(
        Long customerId,
        Quote.QuoteStatus status,
        String notes,
        LocalDate validUntil,
        BigDecimal discountPercent,
        List<QuoteItemDTO> items
) {
    public record QuoteItemDTO(
            Long productId,
            String productName,
            BigDecimal unitPrice,
            int quantity
    ) {}
}
