package cn.har01d.crm.vo;

import cn.har01d.crm.entity.Customer;
import cn.har01d.crm.entity.Tag;

import java.time.LocalDateTime;
import java.util.List;

public record CustomerVO(
        Long id,
        String name,
        String email,
        String phone,
        String company,
        Customer.CustomerStatus status,
        String industry,
        String address,
        String notes,
        List<TagRef> tags,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record TagRef(Long id, String name, String color) {}

    public static CustomerVO from(Customer c) {
        List<TagRef> tagRefs = c.getTags() != null
                ? c.getTags().stream().map(t -> new TagRef(t.getId(), t.getName(), t.getColor())).toList()
                : List.of();
        return new CustomerVO(c.getId(), c.getName(), c.getEmail(), c.getPhone(),
                c.getCompany(), c.getStatus(), c.getIndustry(), c.getAddress(),
                c.getNotes(), tagRefs, c.getCreatedAt(), c.getUpdatedAt());
    }
}
