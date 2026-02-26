package cn.har01d.crm.vo;

import cn.har01d.crm.entity.Contact;

import java.time.LocalDateTime;

public record ContactVO(
        Long id,
        String name,
        String email,
        String phone,
        String position,
        CustomerRef customer,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record CustomerRef(Long id, String name) {}

    public static ContactVO from(Contact c) {
        CustomerRef ref = c.getCustomer() != null
                ? new CustomerRef(c.getCustomer().getId(), c.getCustomer().getName()) : null;
        return new ContactVO(c.getId(), c.getName(), c.getEmail(), c.getPhone(),
                c.getPosition(), ref, c.getNotes(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
