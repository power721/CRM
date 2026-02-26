package cn.har01d.crm.vo;

import cn.har01d.crm.entity.Lead;

import java.time.LocalDateTime;

public record LeadVO(
        Long id,
        String name,
        String email,
        String phone,
        String company,
        String position,
        Lead.LeadSource source,
        Lead.LeadStatus status,
        Integer score,
        String description,
        OwnerRef owner,
        DealRef convertedDeal,
        CustomerRef convertedCustomer,
        LocalDateTime convertedAt,
        boolean duplicate,
        String duplicateOf,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record OwnerRef(Long id, String displayName) {}
    public record DealRef(Long id, String title) {}
    public record CustomerRef(Long id, String name) {}

    public static LeadVO from(Lead l) {
        OwnerRef oRef = l.getOwner() != null
                ? new OwnerRef(l.getOwner().getId(), l.getOwner().getDisplayName()) : null;
        DealRef dRef = l.getConvertedDeal() != null
                ? new DealRef(l.getConvertedDeal().getId(), l.getConvertedDeal().getTitle()) : null;
        CustomerRef cRef = l.getConvertedCustomer() != null
                ? new CustomerRef(l.getConvertedCustomer().getId(), l.getConvertedCustomer().getName()) : null;
        return new LeadVO(l.getId(), l.getName(), l.getEmail(), l.getPhone(),
                l.getCompany(), l.getPosition(), l.getSource(), l.getStatus(),
                l.getScore(), l.getDescription(), oRef, dRef, cRef,
                l.getConvertedAt(), l.isDuplicate(), l.getDuplicateOf(),
                l.getCreatedAt(), l.getUpdatedAt());
    }
}
