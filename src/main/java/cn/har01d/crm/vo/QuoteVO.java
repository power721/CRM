package cn.har01d.crm.vo;

import cn.har01d.crm.entity.Quote;
import cn.har01d.crm.entity.QuoteItem;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record QuoteVO(
        Long id,
        String quoteNumber,
        CustomerRef customer,
        Quote.QuoteStatus status,
        String notes,
        LocalDate validUntil,
        List<QuoteItemVO> items,
        BigDecimal subtotal,
        BigDecimal discountPercent,
        BigDecimal total,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record CustomerRef(Long id, String name) {}

    public record QuoteItemVO(
            Long id,
            Long productId,
            String productName,
            BigDecimal unitPrice,
            int quantity,
            BigDecimal lineTotal
    ) {
        public static QuoteItemVO from(QuoteItem item) {
            return new QuoteItemVO(item.getId(),
                    item.getProduct() != null ? item.getProduct().getId() : null,
                    item.getProductName(), item.getUnitPrice(),
                    item.getQuantity(), item.getLineTotal());
        }
    }

    public static QuoteVO from(Quote q) {
        CustomerRef ref = q.getCustomer() != null
                ? new CustomerRef(q.getCustomer().getId(), q.getCustomer().getName()) : null;
        List<QuoteItemVO> items = q.getItems().stream().map(QuoteItemVO::from).toList();
        return new QuoteVO(q.getId(), q.getQuoteNumber(), ref, q.getStatus(),
                q.getNotes(), q.getValidUntil(), items, q.getSubtotal(),
                q.getDiscountPercent(), q.getTotal(), q.getCreatedAt(), q.getUpdatedAt());
    }
}
