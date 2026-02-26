package cn.har01d.crm.vo;

import cn.har01d.crm.entity.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductVO(
        Long id,
        String name,
        String description,
        BigDecimal price,
        String category,
        String sku,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ProductVO from(Product p) {
        return new ProductVO(p.getId(), p.getName(), p.getDescription(), p.getPrice(),
                p.getCategory(), p.getSku(), p.isActive(), p.getCreatedAt(), p.getUpdatedAt());
    }
}
